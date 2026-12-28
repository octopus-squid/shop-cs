package com.microsoft.shop.cs.domain.enums;

/**
 * 订单状态枚举
 */
public enum OrderStatus {

    PENDING_PAYMENT("待付款"),
    PENDING_SHIPMENT("待发货"),
    SHIPPED("已发货"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static boolean isAllowedValue(String value) {
        for (OrderStatus status : values()) {
            if (status.description.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
