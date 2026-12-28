package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.vo.AfterSaleVO;
import com.microsoft.shop.cs.service.AfterSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 售后服务接口
 */
@Validated
@RestController
@RequestMapping("/api/aftersales")
@Tag(name = "售后", description = "售后申请与进度查询接口（VO 输出；原型无鉴权演示）")
public class AfterSaleController {

    private final AfterSaleService afterSaleService;

    public AfterSaleController(AfterSaleService afterSaleService) {
        this.afterSaleService = afterSaleService;
    }

    @PostMapping
    @Operation(summary = "申请售后", description = "校验售后类型、订单状态、重复申请，并按明细计算可退金额")
    public Result<AfterSaleVO> apply(@Valid @RequestBody AfterSaleApplyRequest request) {
        return Result.ok(afterSaleService.apply(request));
    }

    @GetMapping("/{afterSaleNo}")
    @Operation(summary = "按售后单号查询进度")
    public Result<AfterSaleVO> getByNo(
            @PathVariable @NotBlank @Pattern(regexp = "AS\\d{8,}", message = "售后单号格式不正确") String afterSaleNo) {
        return Result.ok(afterSaleService.getByAfterSaleNo(afterSaleNo));
    }

    @GetMapping("/order/{orderNo}")
    @Operation(summary = "按订单号查询售后单列表")
    public Result<List<AfterSaleVO>> listByOrder(
            @PathVariable @NotBlank @Pattern(regexp = "SO\\d{8,}", message = "订单号格式不正确") String orderNo) {
        return Result.ok(afterSaleService.listByOrderNo(orderNo));
    }
}
