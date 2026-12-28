package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
import com.microsoft.shop.cs.service.impl.ProductServiceImpl;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 商品服务单元测试：复杂分页、分类名映射、排序白名单、详情 404
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductMapper productMapper;
    @Mock
    private CategoryMapper categoryMapper;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productMapper, categoryMapper);
    }

    private Product product() {
        Product p = new Product();
        p.setId(2L);
        p.setName("演示商品-鼠标");
        p.setCategoryId(5L);
        p.setPrice(new BigDecimal("99.50"));
        p.setStock(100);
        p.setDescription("无线静音鼠标");
        p.setStatus(1);
        return p;
    }

    private Category category(Long id, String name) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        return c;
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageMapsCategoryNameAndPaginationFields() {
        when(categoryMapper.selectList(any())).thenReturn(List.of(
                category(4L, "笔记本电脑"), category(5L, "鼠标键盘")));
        when(productMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            Page<Product> page = inv.getArgument(0);
            page.setRecords(List.of(product()));
            page.setTotal(21);
            return page;
        });

        ProductQuery query = new ProductQuery();
        query.setPageNum(2);
        query.setPageSize(10);
        query.setKeyword("鼠标");
        query.setCategoryId(5L);
        query.setMinPrice(new BigDecimal("50"));
        query.setMaxPrice(new BigDecimal("200"));
        query.setStatus(1);
        query.setOnlyInStock(true);

        PageResult<ProductVO> result = productService.page(query);

        assertEquals(21, result.getTotal());
        assertEquals(2, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(3, result.getTotalPages());
        assertEquals(1, result.getRecords().size());
        ProductVO vo = result.getRecords().get(0);
        assertEquals("鼠标键盘", vo.getCategoryName());
        assertEquals("演示商品-鼠标", vo.getName());
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageUnknownCategoryFallsBackToUnclassified() {
        when(categoryMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(productMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            Page<Product> page = inv.getArgument(0);
            Product p = product();
            p.setCategoryId(999L);
            page.setRecords(List.of(p));
            page.setTotal(1);
            return page;
        });

        PageResult<ProductVO> result = productService.page(new ProductQuery());
        assertEquals("未分类", result.getRecords().get(0).getCategoryName());
    }

    @Test
    void pageRejectsSortFieldOutsideWhitelist() {
        ProductQuery query = new ProductQuery();
        query.setSortBy("price;drop table product");
        BusinessException ex = assertThrows(BusinessException.class, () -> productService.page(query));
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
    }

    @Test
    void detailReturnsDescriptionAndCategoryName() {
        when(productMapper.selectById(2L)).thenReturn(product());
        when(categoryMapper.selectList(any())).thenReturn(List.of(category(5L, "鼠标键盘")));

        ProductDetailVO vo = productService.getDetailById(2L);
        assertEquals("无线静音鼠标", vo.getDescription());
        assertEquals("鼠标键盘", vo.getCategoryName());
        assertEquals(1, vo.getStatus());
    }

    @Test
    void detailNotFoundThrows404() {
        when(productMapper.selectById(999L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> productService.getDetailById(999L));
        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void listByNameEmptyThrows404() {
        when(productMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        BusinessException ex = assertThrows(BusinessException.class, () -> productService.listByName("不存在"));
        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void getByIdReturnsEntity() {
        when(productMapper.selectById(2L)).thenReturn(product());
        assertEquals("演示商品-鼠标", productService.getById(2L).getName());
    }

    @Test
    void productVoFromNullReturnsNull() {
        assertNull(ProductVO.from(null, null));
    }

    @Test
    void productDetailVoFromNullReturnsNull() {
        assertNull(ProductDetailVO.from(null, null));
    }

    @Test
    void pageWithAllNullConditionsStillWorks() {
        when(categoryMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(productMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            Page<Product> page = inv.getArgument(0);
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        });
        PageResult<ProductVO> result = productService.page(new ProductQuery());
        assertTrue(result.getRecords().isEmpty());
        assertEquals(0, result.getTotal());
    }
}
