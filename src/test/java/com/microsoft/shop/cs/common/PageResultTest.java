package com.microsoft.shop.cs.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 统一分页响应单元测试
 */
class PageResultTest {

    @Test
    void totalPagesCeilDivision() {
        PageResult<String> result = PageResult.of(List.of("a"), 25, 2, 10);
        assertEquals(25, result.getTotal());
        assertEquals(2, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(3, result.getTotalPages());
    }

    @Test
    void exactMultipleHasNoExtraPage() {
        PageResult<String> result = PageResult.of(List.of("a"), 20, 1, 10);
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void emptyTotalHasZeroPages() {
        PageResult<String> result = PageResult.of(Arrays.asList(), 0, 1, 10);
        assertEquals(0, result.getTotalPages());
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    void nullRecordsConvertedToEmptyList() {
        PageResult<String> result = PageResult.of((List<String>) null, 3, 1, 10);
        assertTrue(result.getRecords().isEmpty());
        assertEquals(1, result.getTotalPages());
    }
}
