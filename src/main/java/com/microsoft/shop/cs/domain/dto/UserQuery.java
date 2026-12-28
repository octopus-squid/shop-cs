package com.microsoft.shop.cs.domain.dto;

import com.microsoft.shop.cs.common.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 用户复杂条件分页查询参数
 */
public class UserQuery extends PageQuery {

    @Schema(description = "登录名或昵称关键字（模糊匹配）", example = "张")
    private String keyword;

    @Schema(description = "状态：1 正常 / 0 禁用", example = "1", allowableValues = {"0", "1"})
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
