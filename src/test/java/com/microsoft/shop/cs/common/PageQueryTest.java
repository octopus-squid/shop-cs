package com.microsoft.shop.cs.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 分页排序基类单元测试：默认值、排序方向、白名单校验
 */
class PageQueryTest {

    @Test
    void defaultValues() {
        PageQuery query = new PageQuery();
        assertEquals(1, query.getPageNum());
        assertEquals(10, query.getPageSize());
        assertEquals("desc", query.getSortOrder());
        assertFalse(query.isAsc());
        assertEquals("createTime", query.resolvedSortBy());
    }

    @Test
    void nullFieldsFallbackToDefaults() {
        PageQuery query = new PageQuery();
        query.setPageNum(null);
        query.setPageSize(null);
        query.setSortOrder(null);
        assertEquals(1, query.getPageNum());
        assertEquals(10, query.getPageSize());
        assertTrue("desc".equalsIgnoreCase(query.getSortOrder()));
        assertFalse(query.isAsc());
    }

    @Test
    void sortOrderCaseInsensitive() {
        PageQuery query = new PageQuery();
        query.setSortOrder("ASC");
        assertTrue(query.isAsc());
    }

    @Test
    void invalidSortOrderThrows400() {
        PageQuery query = new PageQuery();
        query.setSortOrder("up");
        BusinessException ex = assertThrows(BusinessException.class, query::isAsc);
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
    }

    @Test
    void sortWhitelistRejectsInjection() {
        PageQuery query = new PageQuery();
        query.setSortBy("price; DROP TABLE product");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> query.validateSort("id", "price", "createTime"));
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
        assertTrue(ex.getMessage().contains("不支持的排序字段"));
    }

    @Test
    void sortWhitelistAcceptsAllowedField() {
        PageQuery query = new PageQuery();
        query.setSortBy("price");
        assertDoesNotThrow(() -> query.validateSort("id", "price", "createTime"));
    }

    @Test
    void blankSortByFallsBackToDefault() {
        PageQuery query = new PageQuery();
        query.setSortBy("  ");
        assertEquals("createTime", query.resolvedSortBy());
        assertDoesNotThrow(() -> query.validateSort("id", "price", "createTime"));
    }
}
