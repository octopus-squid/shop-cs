package com.microsoft.shop.cs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.entity.Product;
import com.microsoft.shop.cs.mapper.ProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品查询接口（演示 Controller -> Service -> Mapper 链路与数据库查询）
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "商品", description = "商品查询相关接口")
public class ProductController {

    private final ProductMapper productMapper;

    public ProductController(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @GetMapping("/{id}")
    @Operation(summary = "按 ID 查询商品")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在，id=" + id);
        }
        return Result.ok(product);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "按名称模糊查询商品")
    public Result<Product> getByName(@PathVariable String name) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Product::getName, name);
        Product product = productMapper.selectOne(wrapper);
        if (product == null) {
            throw new BusinessException("未找到商品，name=" + name);
        }
        return Result.ok(product);
    }
}
