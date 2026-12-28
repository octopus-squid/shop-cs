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
import com.microsoft.shop.cs.domain.dto.OrderQuery;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import com.microsoft.shop.cs.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 订单接口 MockMvc 单元测试：复杂条件绑定、排序/状态业务错误码、路径参数校验
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    private OrderVO orderVO() {
        OrderVO vo = new OrderVO();
        vo.setOrderNo("SO20261215001");
        vo.setStatus("已发货");
        vo.setTotalAmount(new BigDecimal("6098.50"));
        vo.setReceiverNameMasked("张*");
        vo.setReceiverPhoneMasked("138****0001");
        vo.setAddressMasked("北京市海淀区***");
        return vo;
    }

    @Test
    void pageBindsComplexConditionsAndTimeRange() throws Exception {
        when(orderService.page(any(OrderQuery.class)))
                .thenReturn(PageResult.of(List.of(orderVO()), 1, 1, 5));

        mockMvc.perform(get("/api/orders")
                        .param("pageNum", "1")
                        .param("pageSize", "5")
                        .param("orderNo", "SO2026")
                        .param("userId", "1001")
                        .param("status", "已发货")
                        .param("minAmount", "100")
                        .param("maxAmount", "10000")
                        .param("startTime", "2026-12-01T00:00:00")
                        .param("endTime", "2026-12-31T23:59:59")
                        .param("sortBy", "totalAmount")
                        .param("sortOrder", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].receiverPhoneMasked").value("138****0001"))
                .andExpect(jsonPath("$.data.records[0].addressMasked").value("北京市海淀区***"));

        ArgumentCaptor<OrderQuery> captor = ArgumentCaptor.forClass(OrderQuery.class);
        verify(orderService).page(captor.capture());
        OrderQuery query = captor.getValue();
        assertEquals("SO2026", query.getOrderNo());
        assertEquals(1001L, query.getUserId());
        assertEquals("已发货", query.getStatus());
        assertEquals(new BigDecimal("100"), query.getMinAmount());
        assertEquals(new BigDecimal("10000"), query.getMaxAmount());
        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0, 0), query.getStartTime());
        assertEquals(LocalDateTime.of(2026, 12, 31, 23, 59, 59), query.getEndTime());
        assertEquals("totalAmount", query.getSortBy());
        assertEquals("asc", query.getSortOrder());
    }

    @Test
    void invalidStatusBusinessErrorReturnsCode400() throws Exception {
        when(orderService.page(any(OrderQuery.class)))
                .thenThrow(new BusinessException(ResultCode.PARAM_ERROR.getCode(), "订单状态不合法"));

        mockMvc.perform(get("/api/orders").param("status", "瞎写的状态"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("订单状态不合法")));
    }

    @Test
    void invalidTimeRangeReturns400ByValidation() throws Exception {
        mockMvc.perform(get("/api/orders")
                        .param("startTime", "2026-12-31T00:00:00")
                        .param("endTime", "2026-12-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("开始时间不能晚于结束时间")));
    }

    @Test
    void malformedOrderNoReturns400() throws Exception {
        mockMvc.perform(get("/api/orders/SO123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("订单号格式不正确")));
    }

    @Test
    void malformedUserIdPathReturns400() throws Exception {
        mockMvc.perform(get("/api/orders/user/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("用户ID格式不正确")));
    }

    @Test
    void detailNotFoundReturnsCode404() throws Exception {
        when(orderService.getDetailByOrderNo("SO20261215999"))
                .thenThrow(new BusinessException(ResultCode.NOT_FOUND.getCode(), "订单不存在，订单号：SO20261215999"));

        mockMvc.perform(get("/api/orders/SO20261215999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }
}
