package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.entity.AfterSale;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.entity.OrderItem;
import com.microsoft.shop.cs.domain.vo.AfterSaleVO;
import com.microsoft.shop.cs.mapper.AfterSaleMapper;
import com.microsoft.shop.cs.mapper.OrderItemMapper;
import com.microsoft.shop.cs.service.impl.AfterSaleServiceImpl;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 售后业务校验单元测试：类型、状态、重复申请、退款额计算
 */
@ExtendWith(MockitoExtension.class)
class AfterSaleServiceImplTest {

    @Mock
    private AfterSaleMapper afterSaleMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private OrderService orderService;

    private AfterSaleService afterSaleService;

    @BeforeEach
    void setUp() {
        afterSaleService = new AfterSaleServiceImpl(afterSaleMapper, orderItemMapper, orderService);
    }

    private Order order(String status) {
        Order o = new Order();
        o.setOrderNo("SO20261216002");
        o.setStatus(status);
        o.setTotalAmount(new BigDecimal("99.50"));
        return o;
    }

    private OrderItem item(String orderNo, String name, String price, int qty) {
        OrderItem item = new OrderItem();
        item.setOrderNo(orderNo);
        item.setProductName(name);
        item.setPrice(new BigDecimal(price));
        item.setQuantity(qty);
        return item;
    }

    private AfterSaleApplyRequest request(String type) {
        AfterSaleApplyRequest req = new AfterSaleApplyRequest();
        req.setOrderNo("SO20261216002");
        req.setType(type);
        req.setReason("测试原因");
        return req;
    }

    @SuppressWarnings("unchecked")
    private void mockItems(List<OrderItem> items) {
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(items);
    }

    @SuppressWarnings("unchecked")
    private void mockAfterSales(List<AfterSale> list) {
        when(afterSaleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(list);
    }

    @Test
    void illegalTypeIsRejected() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> afterSaleService.apply(request("随便写的类型")));
        assertTrue(ex.getMessage().contains("不支持的售后类型"));
        verify(afterSaleMapper, never()).insert(any(AfterSale.class));
    }

    @Test
    void cancelledOrderIsRejected() {
        when(orderService.getByOrderNo("SO20261216002")).thenReturn(order("已取消"));
        assertThrows(BusinessException.class, () -> afterSaleService.apply(request("仅退款")));
        verify(afterSaleMapper, never()).insert(any(AfterSale.class));
    }

    @Test
    void duplicateActiveAfterSaleIsRejected() {
        when(orderService.getByOrderNo("SO20261216002")).thenReturn(order("已发货"));
        AfterSale existing = new AfterSale();
        existing.setStatus("处理中");
        mockAfterSales(Collections.singletonList(existing));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> afterSaleService.apply(request("仅退款")));
        assertTrue(ex.getMessage().contains("重复提交"));
        verify(afterSaleMapper, never()).insert(any(AfterSale.class));
    }

    @Test
    void refundAmountCalculatedFromOrderItems() {
        when(orderService.getByOrderNo("SO20261216002")).thenReturn(order("已发货"));
        mockItems(Arrays.asList(item("SO20261216002", "商品A", "5999.00", 1),
                item("SO20261216002", "商品B", "99.50", 1)));
        mockAfterSales(Collections.emptyList());

        AfterSaleVO vo = afterSaleService.apply(request("退货退款"));
        assertEquals(0, new BigDecimal("6098.50").compareTo(vo.getRefundAmount()));
        assertEquals("待审核", vo.getStatus());
        assertTrue(vo.getAfterSaleNo().startsWith("AS"));
        verify(afterSaleMapper).insert(any(AfterSale.class));
    }

    @Test
    void exchangeHasZeroRefund() {
        when(orderService.getByOrderNo("SO20261216002")).thenReturn(order("已发货"));
        mockItems(Collections.singletonList(item("SO20261216002", "商品B", "99.50", 1)));
        mockAfterSales(Collections.emptyList());

        AfterSaleVO vo = afterSaleService.apply(request("换货"));
        assertEquals(0, BigDecimal.ZERO.compareTo(vo.getRefundAmount()));
    }

    @Test
    void completedRefundIsDeducted() {
        mockItems(Collections.singletonList(item("SO20261215001", "商品A", "6098.50", 1)));
        AfterSale done = new AfterSale();
        done.setStatus("已完成");
        done.setType("仅退款");
        done.setRefundAmount(new BigDecimal("5999.00"));
        mockAfterSales(Collections.singletonList(done));

        assertEquals(0, new BigDecimal("99.50").compareTo(
                afterSaleService.calcRefundableAmount("SO20261215001")));
    }
}
