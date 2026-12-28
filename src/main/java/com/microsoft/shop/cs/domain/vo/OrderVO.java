package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.common.SensitiveMask;
import com.microsoft.shop.cs.domain.entity.Order;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单 VO：脱敏后出库，禁止直接返回 Order 实体
 * 收货人姓名、手机号、详细地址均做掩码处理
 */
public class OrderVO {

    @Schema(description = "订单号", example = "SO20261215001")
    private String orderNo;

    @Schema(description = "订单状态：待付款/待发货/已发货/已完成/已取消", example = "已发货")
    private String status;

    @Schema(description = "订单金额", example = "6098.50")
    private BigDecimal totalAmount;

    @Schema(description = "下单时间")
    private LocalDateTime createTime;

    @Schema(description = "脱敏收货人姓名", example = "张*")
    private String receiverNameMasked;

    @Schema(description = "脱敏收货手机号", example = "138****0001")
    private String receiverPhoneMasked;

    @Schema(description = "脱敏收货地址", example = "北京市海淀区***")
    private String addressMasked;

    public static OrderVO from(Order order) {
        if (order == null) {
            return null;
        }
        OrderVO vo = new OrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getStatus());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setCreateTime(order.getCreateTime());
        vo.setReceiverNameMasked(SensitiveMask.name(order.getReceiverName()));
        vo.setReceiverPhoneMasked(SensitiveMask.phone(order.getReceiverPhone()));
        vo.setAddressMasked(SensitiveMask.address(order.getAddress()));
        return vo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getReceiverNameMasked() {
        return receiverNameMasked;
    }

    public void setReceiverNameMasked(String receiverNameMasked) {
        this.receiverNameMasked = receiverNameMasked;
    }

    public String getReceiverPhoneMasked() {
        return receiverPhoneMasked;
    }

    public void setReceiverPhoneMasked(String receiverPhoneMasked) {
        this.receiverPhoneMasked = receiverPhoneMasked;
    }

    public String getAddressMasked() {
        return addressMasked;
    }

    public void setAddressMasked(String addressMasked) {
        this.addressMasked = addressMasked;
    }
}
