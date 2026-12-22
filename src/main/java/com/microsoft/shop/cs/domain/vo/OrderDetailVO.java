package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.entity.OrderItem;
import java.util.List;

/**
 * 订单详情 VO：订单主表 + 明细 + 物流
 */
public class OrderDetailVO {

    private Order order;

    private List<OrderItem> items;

    private String logisticsStatus;

    private String latestTrace;

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public String getLogisticsStatus() {
        return logisticsStatus;
    }

    public void setLogisticsStatus(String logisticsStatus) {
        this.logisticsStatus = logisticsStatus;
    }

    public String getLatestTrace() {
        return latestTrace;
    }

    public void setLatestTrace(String latestTrace) {
        this.latestTrace = latestTrace;
    }
}
