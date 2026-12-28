package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.vo.CategoryVO;
import com.microsoft.shop.cs.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品分类接口
 */
@Validated
@RestController
@RequestMapping("/api/categories")
@Tag(name = "分类", description = "商品分类树查询")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "查询分类树", description = "按 sort 升序组装父子层级，children 为子分类")
    public Result<List<CategoryVO>> tree() {
        return Result.ok(categoryService.listTree());
    }

    @GetMapping("/{id}")
    @Operation(summary = "按 ID 查询分类")
    public Result<CategoryVO> getById(@PathVariable @Positive(message = "分类ID必须为正数") Long id) {
        return Result.ok(categoryService.getById(id));
    }
}
