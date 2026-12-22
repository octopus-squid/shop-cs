package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.entity.AfterSale;
import com.microsoft.shop.cs.service.AfterSaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 售后服务接口
 */
@RestController
@RequestMapping("/api/aftersales")
@Tag(name = "售后", description = "售后申请与进度查询接口")
public class AfterSaleController {

    private final AfterSaleService afterSaleService;

    public AfterSaleController(AfterSaleService afterSaleService) {
        this.afterSaleService = afterSaleService;
    }

    @PostMapping
    @Operation(summary = "申请售后", description = "提交退货/换货/退款申请")
    public Result<AfterSale> apply(@Valid @RequestBody AfterSaleApplyRequest request) {
        return Result.ok(afterSaleService.apply(request));
    }

    @GetMapping("/{afterSaleNo}")
    @Operation(summary = "按售后单号查询进度")
    public Result<AfterSale> getByNo(@PathVariable String afterSaleNo) {
        return Result.ok(afterSaleService.getByAfterSaleNo(afterSaleNo));
    }

    @GetMapping("/order/{orderNo}")
    @Operation(summary = "按订单号查询售后单列表")
    public Result<List<AfterSale>> listByOrder(@PathVariable String orderNo) {
        return Result.ok(afterSaleService.listByOrderNo(orderNo));
    }
}
