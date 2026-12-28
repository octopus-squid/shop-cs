package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.domain.dto.OrderQuery;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import java.util.List;

/**
 * 订单服务
 */
public interface OrderService {

    /** 按订单号查询订单详情（脱敏 VO，含明细与物流） */
    OrderDetailVO getDetailByOrderNo(String orderNo);

    /** 按用户 ID 查询订单列表（脱敏 VO，兼容第 1 周接口） */
    List<OrderVO> listByUserId(Long userId);

    /** 复杂条件分页查询订单列表（脱敏 VO） */
    PageResult<OrderVO> page(OrderQuery query);

    /** 按订单号查询订单实体：仅供内部 Service 编排使用，禁止作为 Controller 返回值直接出库 */
    Order getByOrderNo(String orderNo);
}
