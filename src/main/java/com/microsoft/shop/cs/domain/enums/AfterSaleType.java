package com.microsoft.shop.cs.domain.enums;

/**
 * 售后类型枚举（取代自由字符串）
 */
public enum AfterSaleType {

    REFUND_ONLY("仅退款"),
    RETURN_AND_REFUND("退货退款"),
    EXCHANGE("换货");

    private final String description;

    AfterSaleType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static AfterSaleType from(String value) {
        if (value == null) {
            return null;
        }
        for (AfterSaleType type : values()) {
            if (type.description.equals(value) || type.name().equals(value)) {
                return type;
            }
        }
        return null;
    }
}
