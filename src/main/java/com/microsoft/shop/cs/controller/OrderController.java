package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单查询接口
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单", description = "订单查询相关接口（售后/售前可查询资源）")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderNo}")
    @Operation(summary = "按订单号查询订单详情", description = "返回订单主表、明细与物流信息")
    public Result<OrderDetailVO> getDetail(@PathVariable String orderNo) {
        return Result.ok(orderService.getDetailByOrderNo(orderNo));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "按用户 ID 查询订单列表")
    public Result<List<Order>> listByUser(@PathVariable Long userId) {
        return Result.ok(orderService.listByUserId(userId));
    }
}
