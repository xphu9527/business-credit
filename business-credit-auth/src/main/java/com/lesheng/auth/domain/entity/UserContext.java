package com.lesheng.auth.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户上下文，使用ThreadLocal在请求生命周期内传递当前用户信息
 *
 * @author xphu
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(LoginUser user) {
        CURRENT_USER.set(user);
    }

    /**
     * 获取当前用户
     */
    public static LoginUser getCurrentUser() {
        return CURRENT_USER.get();
    }

    /**
     * 清除当前用户（必须在请求结束时调用，防止内存泄漏）
     */
    public static void clear() {
        CURRENT_USER.remove();
    }

    /**
     * 当前登录用户信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginUser {
        private Long userId;
        private String username;
        private List<String> roles;
        /** 认证方式：JWT / API_KEY */
        private String authType;
    }
}