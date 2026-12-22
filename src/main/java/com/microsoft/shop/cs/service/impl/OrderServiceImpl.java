package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.entity.Logistics;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.entity.OrderItem;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.mapper.LogisticsMapper;
import com.microsoft.shop.cs.mapper.OrderItemMapper;
import com.microsoft.shop.cs.mapper.OrderMapper;
import com.microsoft.shop.cs.service.OrderService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现
 */
@Service
public class OrderServiceImpl implements OrderService {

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
        vo.setOrder(order);
        vo.setItems(items);
        if (logistics != null) {
            vo.setLogisticsStatus(logistics.getStatus());
            vo.setLatestTrace(logistics.getLatestTrace());
        }
        return vo;
    }

    @Override
    public List<Order> listByUserId(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        return orderMapper.selectList(wrapper);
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
