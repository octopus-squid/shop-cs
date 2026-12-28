package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.domain.entity.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 商品详情 VO：在列表字段基础上补充描述与更新时间
 */
public class ProductDetailVO extends ProductVO {

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    public static ProductDetailVO from(Product product, String categoryName) {
        if (product == null) {
            return null;
        }
        ProductDetailVO vo = new ProductDetailVO();
        ProductVO base = ProductVO.from(product, categoryName);
        vo.setId(base.getId());
        vo.setName(base.getName());
        vo.setCategoryId(base.getCategoryId());
        vo.setCategoryName(base.getCategoryName());
        vo.setPrice(base.getPrice());
        vo.setStock(base.getStock());
        vo.setStatus(base.getStatus());
        vo.setCreateTime(base.getCreateTime());
        vo.setDescription(product.getDescription());
        vo.setUpdateTime(product.getUpdateTime());
        return vo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
