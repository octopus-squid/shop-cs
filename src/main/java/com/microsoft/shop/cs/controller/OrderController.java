package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.OrderQuery;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import com.microsoft.shop.cs.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单查询接口
 *
 * 注意：原型阶段无鉴权，正式环境前必须补登录态与订单归属校验。
 */
@Validated
@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单", description = "订单查询相关接口（脱敏 VO 输出；原型无鉴权演示）")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "订单复杂条件分页列表",
            description = "支持订单号模糊、用户ID、状态枚举、金额区间、下单时间范围；"
                    + "sortBy 可选 id/orderNo/totalAmount/createTime，输出脱敏 OrderVO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功（业务码 0）"),
            @ApiResponse(responseCode = "400", description = "参数或订单状态不合法（业务码 400）")
    })
    public Result<PageResult<OrderVO>> page(@Valid OrderQuery query) {
        return Result.ok(orderService.page(query));
    }

    @GetMapping("/{orderNo}")
    @Operation(summary = "按订单号查询订单详情", description = "返回脱敏订单主表、明细与物流信息")
    public Result<OrderDetailVO> getDetail(
            @PathVariable @NotBlank @Pattern(regexp = "SO\\d{8,}", message = "订单号格式不正确") String orderNo) {
        return Result.ok(orderService.getDetailByOrderNo(orderNo));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "按用户 ID 查询订单列表", description = "原型无鉴权演示，正式环境需校验当前登录用户归属")
    public Result<List<OrderVO>> listByUser(
            @PathVariable @Pattern(regexp = "\\d{1,18}", message = "用户ID格式不正确") String userId) {
        return Result.ok(orderService.listByUserId(Long.valueOf(userId)));
    }
}
