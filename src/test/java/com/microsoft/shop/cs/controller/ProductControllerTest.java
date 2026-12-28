package com.microsoft.shop.cs.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.ProductQuery;
import com.microsoft.shop.cs.domain.vo.ProductDetailVO;
import com.microsoft.shop.cs.domain.vo.ProductVO;
import com.microsoft.shop.cs.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 商品接口 MockMvc 单元测试：分页排序绑定、参数校验错误码、业务错误码
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private ProductVO productVO() {
        ProductVO vo = new ProductVO();
        vo.setId(2L);
        vo.setName("演示商品-鼠标");
        vo.setCategoryId(5L);
        vo.setCategoryName("鼠标键盘");
        vo.setPrice(new BigDecimal("99.50"));
        vo.setStock(100);
        vo.setStatus(1);
        return vo;
    }

    @Test
    void pageBindsComplexConditionsAndReturnsUnifiedPageResult() throws Exception {
        when(productService.page(any(ProductQuery.class)))
                .thenReturn(PageResult.of(List.of(productVO()), 21, 2, 10));

        mockMvc.perform(get("/api/products")
                        .param("pageNum", "2")
                        .param("pageSize", "10")
                        .param("keyword", "鼠标")
                        .param("categoryId", "5")
                        .param("minPrice", "50")
                        .param("maxPrice", "200")
                        .param("status", "1")
                        .param("onlyInStock", "true")
                        .param("sortBy", "price")
                        .param("sortOrder", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(21))
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.records[0].name").value("演示商品-鼠标"))
                .andExpect(jsonPath("$.data.records[0].categoryName").value("鼠标键盘"));

        ArgumentCaptor<ProductQuery> captor = ArgumentCaptor.forClass(ProductQuery.class);
        verify(productService).page(captor.capture());
        ProductQuery query = captor.getValue();
        assertEquals(2, query.getPageNum());
        assertEquals(10, query.getPageSize());
        assertEquals("鼠标", query.getKeyword());
        assertEquals(5L, query.getCategoryId());
        assertEquals(new BigDecimal("50"), query.getMinPrice());
        assertEquals(new BigDecimal("200"), query.getMaxPrice());
        assertEquals(1, query.getStatus());
        assertEquals(Boolean.TRUE, query.getOnlyInStock());
        assertEquals("price", query.getSortBy());
        assertEquals("asc", query.getSortOrder());
    }

    @Test
    void pageNumZeroReturns400WithFieldMessage() throws Exception {
        mockMvc.perform(get("/api/products").param("pageNum", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ResultCode.PARAM_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(containsString("页码")));
    }

    @Test
    void pageSizeOver100Returns400() throws Exception {
        mockMvc.perform(get("/api/products").param("pageSize", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("每页条数")));
    }

    @Test
    void invalidSortOrderReturns400() throws Exception {
        mockMvc.perform(get("/api/products").param("sortOrder", "up"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("sortOrder")));
    }

    @Test
    void minPriceGreaterThanMaxPriceReturns400() throws Exception {
        mockMvc.perform(get("/api/products").param("minPrice", "500").param("maxPrice", "100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("最低价不能高于最高价")));
    }

    @Test
    void negativePathIdReturns400() throws Exception {
        mockMvc.perform(get("/api/products/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("商品ID必须为正数")));
    }

    @Test
    void nonNumericPathIdReturns400() throws Exception {
        mockMvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void detailReturnsProductDetailVO() throws Exception {
        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(2L);
        vo.setName("演示商品-鼠标");
        vo.setCategoryName("鼠标键盘");
        vo.setDescription("无线静音鼠标");
        when(productService.getDetailById(2L)).thenReturn(vo);

        mockMvc.perform(get("/api/products/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.categoryName").value("鼠标键盘"))
                .andExpect(jsonPath("$.data.description").value("无线静音鼠标"));
    }

    @Test
    void detailNotFoundReturnsBusinessCode404() throws Exception {
        when(productService.getDetailById(999L))
                .thenThrow(new BusinessException(ResultCode.NOT_FOUND.getCode(), "商品不存在，id=999"));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("商品不存在，id=999"))
                .andExpect(jsonPath("$.data").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void unsupportedMethodReturns405() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/products"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value(ResultCode.METHOD_NOT_ALLOWED.getCode()));
    }
}
