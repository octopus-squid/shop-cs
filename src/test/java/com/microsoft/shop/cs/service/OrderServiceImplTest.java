package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.OrderQuery;
import com.microsoft.shop.cs.domain.entity.Logistics;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import com.microsoft.shop.cs.mapper.LogisticsMapper;
import com.microsoft.shop.cs.mapper.OrderItemMapper;
import com.microsoft.shop.cs.mapper.OrderMapper;
import com.microsoft.shop.cs.service.impl.OrderServiceImpl;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 订单服务单元测试：订单不存在、物流缺失、敏感字段脱敏
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private LogisticsMapper logisticsMapper;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderMapper, orderItemMapper, logisticsMapper);
    }

    private Order order() {
        Order o = new Order();
        o.setOrderNo("SO20261215001");
        o.setStatus("已发货");
        o.setReceiverName("张三");
        o.setReceiverPhone("13800000001");
        o.setAddress("北京市海淀区测试路1号");
        return o;
    }

    @Test
    void orderNotFoundThrows404() {
        when(orderMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.getDetailByOrderNo("SO99999999999"));
        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void missingLogisticsHasSafeDefault() {
        when(orderMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order());
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(logisticsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        OrderDetailVO vo = orderService.getDetailByOrderNo("SO20261215001");
        assertEquals("暂无物流信息", vo.getLogisticsStatus());
        assertEquals("暂无物流轨迹，请稍后再查", vo.getLatestTrace());
        assertEquals("张*", vo.getOrder().getReceiverNameMasked());
        assertEquals("138****0001", vo.getOrder().getReceiverPhoneMasked());
        assertEquals("北京市海淀区***", vo.getOrder().getAddressMasked());
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageReturnsMaskedVosWithPagination() {
        when(orderMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            Page<Order> page = inv.getArgument(0);
            Order o = order();
            o.setTotalAmount(new BigDecimal("6098.50"));
            page.setRecords(List.of(o));
            page.setTotal(2);
            return page;
        });
        OrderQuery query = new OrderQuery();
        query.setUserId(1001L);
        query.setStatus("已发货");
        query.setOrderNo("SO2026");
        query.setMinAmount(new BigDecimal("100"));
        query.setMaxAmount(new BigDecimal("10000"));
        query.setSortBy("totalAmount");
        query.setSortOrder("asc");

        PageResult<OrderVO> result = orderService.page(query);

        assertEquals(2, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("张*", result.getRecords().get(0).getReceiverNameMasked());
        assertEquals("138****0001", result.getRecords().get(0).getReceiverPhoneMasked());
    }

    @Test
    void pageRejectsInvalidStatus() {
        OrderQuery query = new OrderQuery();
        query.setStatus("不存在的状态");
        BusinessException ex = assertThrows(BusinessException.class, () -> orderService.page(query));
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
    }

    @Test
    void pageRejectsSortFieldOutsideWhitelist() {
        OrderQuery query = new OrderQuery();
        query.setSortBy("receiver_phone");
        BusinessException ex = assertThrows(BusinessException.class, () -> orderService.page(query));
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
    }

    @Test
    void logisticsNullFieldsHasSafeDefault() {
        when(orderMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(order());
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        Logistics logistics = new Logistics();
        when(logisticsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(logistics);

        OrderDetailVO vo = orderService.getDetailByOrderNo("SO20261215001");
        assertEquals("暂无物流信息", vo.getLogisticsStatus());
        assertEquals("暂无物流轨迹，请稍后再查", vo.getLatestTrace());
    }
}
