package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.domain.entity.AfterSale;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 售后单 VO：避免实体直接出库
 */
public class AfterSaleVO {

    private String afterSaleNo;
    private String orderNo;
    private String type;
    private String status;
    private String reason;
    private BigDecimal refundAmount;
    private LocalDateTime createTime;

    public static AfterSaleVO from(AfterSale afterSale) {
        if (afterSale == null) {
            return null;
        }
        AfterSaleVO vo = new AfterSaleVO();
        vo.setAfterSaleNo(afterSale.getAfterSaleNo());
        vo.setOrderNo(afterSale.getOrderNo());
        vo.setType(afterSale.getType());
        vo.setStatus(afterSale.getStatus());
        vo.setReason(afterSale.getReason());
        vo.setRefundAmount(afterSale.getRefundAmount());
        vo.setCreateTime(afterSale.getCreateTime());
        return vo;
    }

    public String getAfterSaleNo() {
        return afterSaleNo;
    }

    public void setAfterSaleNo(String afterSaleNo) {
        this.afterSaleNo = afterSaleNo;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
