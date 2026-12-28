package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.entity.AfterSale;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.entity.OrderItem;
import com.microsoft.shop.cs.domain.enums.AfterSaleStatus;
import com.microsoft.shop.cs.domain.enums.AfterSaleType;
import com.microsoft.shop.cs.domain.enums.OrderStatus;
import com.microsoft.shop.cs.domain.vo.AfterSaleVO;
import com.microsoft.shop.cs.mapper.AfterSaleMapper;
import com.microsoft.shop.cs.mapper.OrderItemMapper;
import com.microsoft.shop.cs.service.AfterSaleService;
import com.microsoft.shop.cs.service.OrderService;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 售后服务实现
 *
 * 业务校验：售后类型枚举化、订单状态校验、重复申请拦截、退款额按明细与已退金额计算。
 */
@Service
public class AfterSaleServiceImpl implements AfterSaleService {

    private static final DateTimeFormatter NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AfterSaleMapper afterSaleMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderService orderService;

    public AfterSaleServiceImpl(AfterSaleMapper afterSaleMapper,
                                OrderItemMapper orderItemMapper,
                                OrderService orderService) {
        this.afterSaleMapper = afterSaleMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderService = orderService;
    }

    @Override
    public AfterSaleVO apply(AfterSaleApplyRequest request) {
        // 1. 售后类型必须是枚举值
        AfterSaleType type = AfterSaleType.from(request.getType());
        if (type == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "不支持的售后类型：" + request.getType() + "，仅支持：仅退款/退货退款/换货");
        }

        // 2. 订单存在性 + 状态校验
        Order order = orderService.getByOrderNo(request.getOrderNo());
        String status = order.getStatus();
        if (OrderStatus.PENDING_PAYMENT.getDescription().equals(status)
                || OrderStatus.CANCELLED.getDescription().equals(status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "当前订单状态（" + status + "）不允许申请售后");
        }
        if (OrderStatus.PENDING_SHIPMENT.getDescription().equals(status)
                && type != AfterSaleType.REFUND_ONLY) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "待发货订单仅支持申请「仅退款」");
        }

        // 3. 重复申请校验：同一订单存在未完结售后单时拒绝
        List<AfterSale> existing = listEntitiesByOrderNo(request.getOrderNo());
        boolean hasActive = existing.stream()
                .anyMatch(a -> !AfterSaleStatus.isFinished(a.getStatus()));
        if (hasActive) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "该订单已有处理中的售后申请，请勿重复提交");
        }

        // 4. 按订单明细与已退金额计算可退金额
        BigDecimal refundable = calcRefundableAmount(request.getOrderNo());
        BigDecimal refundAmount = type == AfterSaleType.EXCHANGE
                ? BigDecimal.ZERO.setScale(2)
                : refundable;
        if (type != AfterSaleType.EXCHANGE && refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该订单可退金额为 0，无法申请退款");
        }

        // 5. 生成售后单号：时间戳 + 4 位随机数（数据库对 after_sale_no 有唯一索引兜底）
        AfterSale afterSale = new AfterSale();
        afterSale.setAfterSaleNo(generateAfterSaleNo());
        afterSale.setOrderNo(request.getOrderNo());
        afterSale.setType(type.getDescription());
        afterSale.setReason(request.getReason());
        afterSale.setStatus(AfterSaleStatus.PENDING_REVIEW.getDescription());
        afterSale.setRefundAmount(refundAmount);
        afterSale.setCreateTime(LocalDateTime.now());

        afterSaleMapper.insert(afterSale);
        return AfterSaleVO.from(afterSale);
    }

    @Override
    public AfterSaleVO getByAfterSaleNo(String afterSaleNo) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSale::getAfterSaleNo, afterSaleNo);
        AfterSale afterSale = afterSaleMapper.selectOne(wrapper);
        if (afterSale == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "售后单不存在：" + afterSaleNo);
        }
        return AfterSaleVO.from(afterSale);
    }

    @Override
    public List<AfterSaleVO> listByOrderNo(String orderNo) {
        return listEntitiesByOrderNo(orderNo).stream()
                .map(AfterSaleVO::from)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calcRefundableAmount(String orderNo) {
        // 订单商品明细合计
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderNo, orderNo);
        BigDecimal itemTotal = orderItemMapper.selectList(itemWrapper).stream()
                .map(this::itemAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 扣除已完成的退款（换货不产生退款）
        BigDecimal alreadyRefunded = listEntitiesByOrderNo(orderNo).stream()
                .filter(a -> AfterSaleStatus.COMPLETED.getDescription().equals(a.getStatus()))
                .filter(a -> a.getRefundAmount() != null)
                .filter(a -> !AfterSaleType.EXCHANGE.getDescription().equals(a.getType()))
                .map(AfterSale::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal refundable = itemTotal.subtract(alreadyRefunded);
        return refundable.max(BigDecimal.ZERO).setScale(2);
    }

    private BigDecimal itemAmount(OrderItem item) {
        BigDecimal price = item.getPrice() == null ? BigDecimal.ZERO : item.getPrice();
        int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    private List<AfterSale> listEntitiesByOrderNo(String orderNo) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSale::getOrderNo, orderNo);
        return afterSaleMapper.selectList(wrapper);
    }

    private String generateAfterSaleNo() {
        String time = LocalDateTime.now().format(NO_TIME);
        int suffix = 1000 + RANDOM.nextInt(9000);
        return "AS" + time + suffix;
    }
}
