package com.microsoft.shop.cs.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collections;
import java.util.List;

/**
 * 订单详情 VO：脱敏订单主表 + 明细 VO + 物流（实体不直接出库）
 */
public class OrderDetailVO {

    @Schema(description = "脱敏订单主表")
    private OrderVO order;

    @Schema(description = "订单明细列表（下单快照）")
    private List<OrderItemVO> items;

    @Schema(description = "物流状态；无物流时为「暂无物流信息」", example = "运输中")
    private String logisticsStatus;

    @Schema(description = "最新物流轨迹；无物流时为「暂无物流轨迹，请稍后再查」", example = "快件已到达【北京市分拣中心】，准备派送")
    private String latestTrace;

    public OrderVO getOrder() {
        return order;
    }

    public void setOrder(OrderVO order) {
        this.order = order;
    }

    public List<OrderItemVO> getItems() {
        return items == null ? Collections.emptyList() : items;
    }

    public void setItems(List<OrderItemVO> items) {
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
