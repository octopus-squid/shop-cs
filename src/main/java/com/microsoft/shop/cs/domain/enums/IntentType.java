package com.microsoft.shop.cs.domain.enums;

/**
 * 用户意图类型
 * 对应架构设计中数据流分支：
 * - ORDER / LOGISTICS / AFTER_SALE_STATUS：数据库可查类
 * - FAQ / AFTER_SALE_POLICY：FAQ 文档检索类
 * - HUMAN_AGENT：转人工
 * - FALLBACK：未识别兜底
 */
public enum IntentType {

    /** 订单查询 */
    ORDER_QUERY("订单查询"),
    /** 物流查询 */
    LOGISTICS_QUERY("物流查询"),
    /** 售后政策咨询（FAQ 类） */
    AFTER_SALE_POLICY("售后政策"),
    /** 售后进度查询（数据库类） */
    AFTER_SALE_STATUS("售后进度"),
    /** 商品咨询 */
    PRODUCT_QUERY("商品咨询"),
    /** 通用 FAQ */
    FAQ("常见问题"),
    /** 转人工（独立意图） */
    HUMAN_AGENT("转人工"),
    /** 未识别，走兜底 */
    FALLBACK("兜底");

    private final String description;

    IntentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
