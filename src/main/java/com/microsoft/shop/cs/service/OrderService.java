package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import java.util.List;

/**
 * 订单服务
 */
public interface OrderService {

    /** 按订单号查询订单详情（含明细与物流） */
    OrderDetailVO getDetailByOrderNo(String orderNo);

    /** 按用户 ID 查询订单列表 */
    List<Order> listByUserId(Long userId);

    /** 按订单号查询订单（客服问答内部使用） */
    Order getByOrderNo(String orderNo);
}
