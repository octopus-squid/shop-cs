package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.entity.AfterSale;
import java.util.List;

/**
 * 售后服务
 */
public interface AfterSaleService {

    /** 申请售后 */
    AfterSale apply(AfterSaleApplyRequest request);

    /** 按售后单号查询进度 */
    AfterSale getByAfterSaleNo(String afterSaleNo);

    /** 按订单号查询售后单列表 */
    List<AfterSale> listByOrderNo(String orderNo);
}
