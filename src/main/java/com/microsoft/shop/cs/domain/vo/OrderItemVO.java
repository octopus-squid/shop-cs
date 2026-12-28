package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.domain.entity.OrderItem;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * 订单明细 VO（下单快照信息，无敏感字段；实体不直接出库）
 */
public class OrderItemVO {

    @Schema(description = "明细ID", example = "1")
    private Long id;

    @Schema(description = "订单号", example = "SO20261215001")
    private String orderNo;

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品名称（下单快照）", example = "演示商品-笔记本")
    private String productName;

    @Schema(description = "数量", example = "1")
    private Integer quantity;

    @Schema(description = "单价（下单快照）", example = "5999.00")
    private BigDecimal price;

    public static OrderItemVO from(OrderItem item) {
        if (item == null) {
            return null;
        }
        OrderItemVO vo = new OrderItemVO();
        vo.setId(item.getId());
        vo.setOrderNo(item.getOrderNo());
        vo.setProductId(item.getProductId());
        vo.setProductName(item.getProductName());
        vo.setQuantity(item.getQuantity());
        vo.setPrice(item.getPrice());
        return vo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
