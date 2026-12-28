package com.microsoft.shop.cs.domain.enums;

/**
 * 售后单状态枚举
 */
public enum AfterSaleStatus {

    PENDING_REVIEW("待审核"),
    PROCESSING("处理中"),
    COMPLETED("已完成"),
    REJECTED("已驳回");

    private final String description;

    AfterSaleStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static boolean isFinished(String status) {
        return COMPLETED.description.equals(status) || REJECTED.description.equals(status);
    }
}
