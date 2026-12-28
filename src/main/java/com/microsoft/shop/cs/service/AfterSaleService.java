package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.dto.AfterSaleApplyRequest;
import com.microsoft.shop.cs.domain.vo.AfterSaleVO;
import java.util.List;

/**
 * 售后服务
 */
public interface AfterSaleService {

    /** 申请售后（含业务校验与退款额计算），返回脱敏 VO */
    AfterSaleVO apply(AfterSaleApplyRequest request);

    /** 按售后单号查询进度 */
    AfterSaleVO getByAfterSaleNo(String afterSaleNo);

    /** 按订单号查询售后单列表 */
    List<AfterSaleVO> listByOrderNo(String orderNo);

    /** 计算订单当前可退金额：按商品明细合计扣除已完成退款 */
    java.math.BigDecimal calcRefundableAmount(String orderNo);
}
