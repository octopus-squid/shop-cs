package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.OrderQuery;
import com.microsoft.shop.cs.domain.entity.Logistics;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.entity.OrderItem;
import com.microsoft.shop.cs.domain.enums.OrderStatus;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.domain.vo.OrderItemVO;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import com.microsoft.shop.cs.mapper.LogisticsMapper;
import com.microsoft.shop.cs.mapper.OrderItemMapper;
import com.microsoft.shop.cs.mapper.OrderMapper;
import com.microsoft.shop.cs.service.OrderService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final String NO_LOGISTICS_STATUS = "暂无物流信息";
    private static final String NO_LOGISTICS_TRACE = "暂无物流轨迹，请稍后再查";

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final LogisticsMapper logisticsMapper;

    public OrderServiceImpl(OrderMapper orderMapper,
                            OrderItemMapper orderItemMapper,
                            LogisticsMapper logisticsMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.logisticsMapper = logisticsMapper;
    }

    @Override
    public OrderDetailVO getDetailByOrderNo(String orderNo) {
        Order order = getByOrderNo(orderNo);

        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderNo, orderNo);
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);

        LambdaQueryWrapper<Logistics> logisticsWrapper = new LambdaQueryWrapper<>();
        logisticsWrapper.eq(Logistics::getOrderNo, orderNo);
        Logistics logistics = logisticsMapper.selectOne(logisticsWrapper);

        OrderDetailVO vo = new OrderDetailVO();
        vo.setOrder(OrderVO.from(order));
        vo.setItems(items.stream().map(OrderItemVO::from).collect(Collectors.toList()));
        if (logistics == null) {
            vo.setLogisticsStatus(NO_LOGISTICS_STATUS);
            vo.setLatestTrace(NO_LOGISTICS_TRACE);
        } else {
            vo.setLogisticsStatus(logistics.getStatus() == null ? NO_LOGISTICS_STATUS : logistics.getStatus());
            vo.setLatestTrace(logistics.getLatestTrace() == null ? NO_LOGISTICS_TRACE : logistics.getLatestTrace());
        }
        return vo;
    }

    @Override
    public List<OrderVO> listByUserId(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        return orderMapper.selectList(wrapper).stream()
                .map(OrderVO::from)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<OrderVO> page(OrderQuery query) {
        query.validateSort("id", "orderNo", "totalAmount", "createTime");
        if (query.getStatus() != null && !OrderStatus.isAllowedValue(query.getStatus())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                    "订单状态不合法，可选：" + java.util.Arrays.stream(OrderStatus.values())
                            .map(OrderStatus::getDescription).collect(Collectors.joining("/")));
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getOrderNo() != null && !query.getOrderNo().isBlank(),
                        Order::getOrderNo, query.getOrderNo())
                .eq(query.getUserId() != null, Order::getUserId, query.getUserId())
                .eq(query.getStatus() != null, Order::getStatus, query.getStatus())
                .ge(query.getMinAmount() != null, Order::getTotalAmount, query.getMinAmount())
                .le(query.getMaxAmount() != null, Order::getTotalAmount, query.getMaxAmount())
                .ge(query.getStartTime() != null, Order::getCreateTime, query.getStartTime())
                .le(query.getEndTime() != null, Order::getCreateTime, query.getEndTime());

        boolean asc = query.isAsc();
        switch (query.resolvedSortBy()) {
            case "id" -> wrapper.orderBy(true, asc, Order::getId);
            case "orderNo" -> wrapper.orderBy(true, asc, Order::getOrderNo);
            case "totalAmount" -> wrapper.orderBy(true, asc, Order::getTotalAmount);
            default -> wrapper.orderBy(true, asc, Order::getCreateTime);
        }
        if (!"id".equals(query.resolvedSortBy())) {
            wrapper.orderBy(true, true, Order::getId);
        }

        Page<Order> page = new Page<>(query.getPageNum(), query.getPageSize());
        orderMapper.selectPage(page, wrapper);
        List<OrderVO> records = page.getRecords().stream()
                .map(OrderVO::from)
                .collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "订单不存在，订单号：" + orderNo);
        }
        return order;
    }
}
