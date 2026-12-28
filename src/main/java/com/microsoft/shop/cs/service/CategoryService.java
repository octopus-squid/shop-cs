package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.vo.CategoryVO;
import java.util.List;

/**
 * 商品分类服务
 */
public interface CategoryService {

    /** 查询分类树（按 sort 升序组装父子关系） */
    List<CategoryVO> listTree();

    /** 按 ID 查询分类 */
    CategoryVO getById(Long id);
}
