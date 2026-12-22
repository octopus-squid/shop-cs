package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.entity.AfterSale;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.mapper.AfterSaleMapper;
import com.microsoft.shop.cs.service.AfterSaleService;
import com.microsoft.shop.cs.service.OrderService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * 售后服务实现
 */
@Service
public class AfterSaleServiceImpl implements AfterSaleService {

    private final AfterSaleMapper afterSaleMapper;
    private final OrderService orderService;

    public AfterSaleServiceImpl(AfterSaleMapper afterSaleMapper, OrderService orderService) {
        this.afterSaleMapper = afterSaleMapper;
        this.orderService = orderService;
    }

    @Override
    public AfterSale apply(AfterSaleApplyRequest request) {
        // 校验订单是否存在（复用订单服务）
        Order order = orderService.getByOrderNo(request.getOrderNo());

        AfterSale afterSale = new AfterSale();
        afterSale.setAfterSaleNo("AS" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        afterSale.setOrderNo(request.getOrderNo());
        afterSale.setType(request.getType());
        afterSale.setReason(request.getReason());
        afterSale.setStatus("待审核");
        afterSale.setRefundAmount(order.getTotalAmount());
        afterSale.setCreateTime(LocalDateTime.now());

        afterSaleMapper.insert(afterSale);
        return afterSale;
    }

    @Override
    public AfterSale getByAfterSaleNo(String afterSaleNo) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSale::getAfterSaleNo, afterSaleNo);
        AfterSale afterSale = afterSaleMapper.selectOne(wrapper);
        if (afterSale == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "售后单不存在：" + afterSaleNo);
        }
        return afterSale;
    }

    @Override
    public List<AfterSale> listByOrderNo(String orderNo) {
        LambdaQueryWrapper<AfterSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AfterSale::getOrderNo, orderNo);
        return afterSaleMapper.selectList(wrapper);
    }
}
