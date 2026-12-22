package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.vo.FaqVO;
import java.util.List;

/**
 * FAQ 检索服务
 */
public interface FaqService {

    /** 按关键词检索 FAQ，返回按得分降序排列的结果（原型阶段用简单关键词匹配） */
    List<FaqVO> search(String keyword);

    /** 检索得分最高的单条 FAQ */
    FaqVO searchTopOne(String keyword);

    /** 查询全部 FAQ（用于列表展示） */
    List<FaqVO> listAll();
}
