package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.domain.dto.ProductQuery;
import com.microsoft.shop.cs.domain.entity.Product;
import com.microsoft.shop.cs.domain.vo.ProductDetailVO;
import com.microsoft.shop.cs.domain.vo.ProductVO;
import java.util.List;

/**
 * 商品服务
 */
public interface ProductService {

    /** 按 ID 查询商品实体（仅供内部 Service 编排使用） */
    Product getById(Long id);

    /** 按 ID 查询商品详情 VO（含分类名与描述） */
    ProductDetailVO getDetailById(Long id);

    /** 按名称模糊查询商品（兼容第 1 周接口） */
    List<Product> listByName(String name);

    /** 复杂条件分页查询商品列表 */
    PageResult<ProductVO> page(ProductQuery query);
}
