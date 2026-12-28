package com.microsoft.shop.cs.domain.dto;

import com.microsoft.shop.cs.common.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

/**
 * 商品复杂条件分页查询参数
 */
public class ProductQuery extends PageQuery {

    @Schema(description = "商品名称关键字（模糊匹配）", example = "鼠标")
    private String keyword;

    @Schema(description = "分类ID（含子分类由前端传入具体ID）", example = "5")
    private Long categoryId;

    @Schema(description = "最低价", example = "50.00")
    @DecimalMin(value = "0.00", message = "最低价不能为负数")
    private BigDecimal minPrice;

    @Schema(description = "最高价", example = "1000.00")
    @DecimalMin(value = "0.00", message = "最高价不能为负数")
    private BigDecimal maxPrice;

    @Schema(description = "商品状态：1 上架 / 0 下架", example = "1", allowableValues = {"0", "1"})
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    @Schema(description = "仅查询有库存商品（stock > 0）", example = "true")
    private Boolean onlyInStock;

    @AssertTrue(message = "最低价不能高于最高价")
    public boolean isPriceRangeValid() {
        return minPrice == null || maxPrice == null || minPrice.compareTo(maxPrice) <= 0;
    }

    @Override
    public String defaultSortBy() {
        return "createTime";
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Boolean getOnlyInStock() {
        return onlyInStock;
    }

    public void setOnlyInStock(Boolean onlyInStock) {
        this.onlyInStock = onlyInStock;
    }
}
