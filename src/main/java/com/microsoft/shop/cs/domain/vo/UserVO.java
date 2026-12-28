package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.common.SensitiveMask;
import com.microsoft.shop.cs.domain.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 用户 VO：昵称、手机号、邮箱脱敏后出库，禁止直接返回 User 实体
 */
public class UserVO {

    @Schema(description = "用户ID", example = "1001")
    private Long id;

    @Schema(description = "登录名", example = "zhangsan")
    private String username;

    @Schema(description = "脱敏昵称", example = "张*")
    private String nicknameMasked;

    @Schema(description = "脱敏手机号", example = "138****0001")
    private String phoneMasked;

    @Schema(description = "脱敏邮箱", example = "z***@example.com")
    private String emailMasked;

    @Schema(description = "状态：1 正常 / 0 禁用", example = "1")
    private Integer status;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;

    public static UserVO from(User user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNicknameMasked(SensitiveMask.name(user.getNickname()));
        vo.setPhoneMasked(SensitiveMask.phone(user.getPhone()));
        vo.setEmailMasked(SensitiveMask.email(user.getEmail()));
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNicknameMasked() {
        return nicknameMasked;
    }

    public void setNicknameMasked(String nicknameMasked) {
        this.nicknameMasked = nicknameMasked;
    }

    public String getPhoneMasked() {
        return phoneMasked;
    }

    public void setPhoneMasked(String phoneMasked) {
        this.phoneMasked = phoneMasked;
    }

    public String getEmailMasked() {
        return emailMasked;
    }

    public void setEmailMasked(String emailMasked) {
        this.emailMasked = emailMasked;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
