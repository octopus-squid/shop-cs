package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.ProductQuery;
import com.microsoft.shop.cs.domain.entity.Category;
import com.microsoft.shop.cs.domain.entity.Product;
import com.microsoft.shop.cs.domain.vo.ProductDetailVO;
import com.microsoft.shop.cs.domain.vo.ProductVO;
import com.microsoft.shop.cs.mapper.CategoryMapper;
import com.microsoft.shop.cs.mapper.ProductMapper;
import com.microsoft.shop.cs.service.ProductService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 商品服务实现：复杂条件查询、分页、白名单排序
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final String UNCLASSIFIED = "未分类";

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    public ProductServiceImpl(ProductMapper productMapper, CategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "商品不存在，id=" + id);
        }
        return product;
    }

    @Override
    public ProductDetailVO getDetailById(Long id) {
        Product product = getById(id);
        String categoryName = categoryNames().get(product.getCategoryId());
        return ProductDetailVO.from(product,
                categoryName == null ? UNCLASSIFIED : categoryName);
    }

    @Override
    public List<Product> listByName(String name) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Product::getName, name);
        List<Product> products = productMapper.selectList(wrapper);
        if (products.isEmpty()) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "未找到商品，name=" + name);
        }
        return products;
    }

    @Override
    public PageResult<ProductVO> page(ProductQuery query) {
        query.validateSort("id", "price", "stock", "createTime", "updateTime");

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getKeyword() != null && !query.getKeyword().isBlank(),
                        Product::getName, query.getKeyword())
                .eq(query.getCategoryId() != null, Product::getCategoryId, query.getCategoryId())
                .ge(query.getMinPrice() != null, Product::getPrice, query.getMinPrice())
                .le(query.getMaxPrice() != null, Product::getPrice, query.getMaxPrice())
                .eq(query.getStatus() != null, Product::getStatus, query.getStatus())
                .gt(Boolean.TRUE.equals(query.getOnlyInStock()), Product::getStock, 0);

        boolean asc = query.isAsc();
        switch (query.resolvedSortBy()) {
            case "id" -> wrapper.orderBy(true, asc, Product::getId);
            case "price" -> wrapper.orderBy(true, asc, Product::getPrice);
            case "stock" -> wrapper.orderBy(true, asc, Product::getStock);
            case "updateTime" -> wrapper.orderBy(true, asc, Product::getUpdateTime);
            default -> wrapper.orderBy(true, asc, Product::getCreateTime);
        }
        // 追加 id 保证分页排序稳定性
        if (!"id".equals(query.resolvedSortBy())) {
            wrapper.orderBy(true, true, Product::getId);
        }

        Page<Product> page = new Page<>(query.getPageNum(), query.getPageSize());
        productMapper.selectPage(page, wrapper);

        Map<Long, String> names = categoryNames();
        List<ProductVO> records = page.getRecords().stream()
                .map(p -> ProductVO.from(p, names.getOrDefault(p.getCategoryId(), UNCLASSIFIED)))
                .collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 一次查出分类名映射，避免逐条查库造成 N+1 */
    private Map<Long, String> categoryNames() {
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<>());
        if (categories == null || categories.isEmpty()) {
            return Collections.emptyMap();
        }
        return categories.stream().collect(Collectors.toMap(
                Category::getId, Category::getName, (existing, replacement) -> existing));
    }
}
