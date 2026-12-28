package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.ProductQuery;
import com.microsoft.shop.cs.domain.vo.ProductDetailVO;
import com.microsoft.shop.cs.domain.vo.ProductVO;
import com.microsoft.shop.cs.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品查询接口（Controller -> Service -> Mapper 链路，统一返回 VO）
 */
@Validated
@RestController
@RequestMapping("/api/products")
@Tag(name = "商品", description = "商品列表/详情查询，支持复杂条件、分页与白名单排序")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "商品复杂条件分页列表",
            description = "支持名称模糊、分类、价格区间、上架状态、仅看有库存；"
                    + "sortBy 可选 id/price/stock/createTime/updateTime，sortOrder 可选 asc/desc")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功（业务码 0）"),
            @ApiResponse(responseCode = "400", description = "分页/排序/价格区间参数不合法（业务码 400）")
    })
    public Result<PageResult<ProductVO>> page(@Valid ProductQuery query) {
        return Result.ok(productService.page(query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "按 ID 查询商品详情", description = "返回 ProductDetailVO，含分类名与商品描述")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "404", description = "商品不存在（业务码 404）")
    })
    public Result<ProductDetailVO> getById(
            @Parameter(description = "商品ID", required = true, example = "1")
            @PathVariable @Positive(message = "商品ID必须为正数") Long id) {
        return Result.ok(productService.getDetailById(id));
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "按名称模糊查询商品列表（兼容旧接口）", description = "可能返回多条匹配商品")
    public Result<List<ProductVO>> getByName(
            @Parameter(description = "商品名称关键字", required = true, example = "鼠标")
            @PathVariable @NotBlank String name) {
        return Result.ok(productService.listByName(name).stream()
                .map(p -> ProductVO.from(p, null))
                .collect(java.util.stream.Collectors.toList()));
    }
}
