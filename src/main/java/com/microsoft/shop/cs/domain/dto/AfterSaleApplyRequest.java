package com.microsoft.shop.cs.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 申请售后请求 DTO
 */
public class AfterSaleApplyRequest {

    @NotBlank(message = "订单号不能为空")
    @Size(max = 64, message = "订单号长度不能超过 64")
    private String orderNo;

    @NotBlank(message = "售后类型不能为空")
    private String type;

    @NotBlank(message = "售后原因不能为空")
    @Size(max = 200, message = "售后原因长度不能超过 200")
    private String reason;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
