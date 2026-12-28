package com.microsoft.shop.cs.common;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/**
 * 统一分页与排序请求基类：所有分页查询 DTO 继承此类
 *
 * <p>排序字段不接受任意 SQL 片段，由各 Service 用白名单校验后映射到实体属性，防止 SQL 注入。
 */
public class PageQuery {

    @Schema(description = "页码，从 1 开始", example = "1", defaultValue = "1")
    @Min(value = 1, message = "页码不能小于 1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数，1~100", example = "10", defaultValue = "10")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private Integer pageSize = 10;

    @Schema(description = "排序字段（可选值见各接口文档）", example = "createTime")
    private String sortBy;

    @Schema(description = "排序方向：asc / desc，大小写不敏感", example = "desc", allowableValues = {"asc", "desc"})
    @Pattern(regexp = "(?i)asc|desc", message = "sortOrder 只能为 asc 或 desc")
    private String sortOrder = "desc";

    public Integer getPageNum() {
        return pageNum == null ? 1 : pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize == null ? 10 : pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder == null ? "desc" : sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    /** 解析排序方向，非 asc/desc 一律按参数错误处理 */
    public boolean isAsc() {
        String order = getSortOrder().trim().toLowerCase();
        if ("asc".equals(order)) {
            return true;
        }
        if ("desc".equals(order)) {
            return false;
        }
        throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                "sortOrder 只能为 asc 或 desc，当前值：" + getSortOrder());
    }

    /** 校验排序字段是否在白名单内 */
    public void validateSort(String... allowedFields) {
        String field = getSortBy();
        if (field == null || field.isBlank()) {
            return;
        }
        for (String allowed : allowedFields) {
            if (allowed.equals(field.trim())) {
                return;
            }
        }
        throw new BusinessException(ResultCode.PARAM_ERROR.getCode(),
                "不支持的排序字段：" + field + "，可选：" + String.join(", ", allowedFields));
    }

    /** 供子类覆盖：返回默认排序字段 */
    public String defaultSortBy() {
        return "createTime";
    }

    /** 解析最终排序字段（未传时取接口默认值） */
    public String resolvedSortBy() {
        String field = getSortBy();
        return (field == null || field.isBlank()) ? defaultSortBy() : field.trim();
    }
}
