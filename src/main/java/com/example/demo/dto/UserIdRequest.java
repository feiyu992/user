package com.example.demo.dto;

import javax.validation.constraints.NotNull;

/**
 * 用户 ID 请求 DTO（用于权限校验）
 */
public class UserIdRequest {

    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    private Boolean isAdmin;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Boolean getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(Boolean isAdmin) {
        this.isAdmin = isAdmin;
    }
}
