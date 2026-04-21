package com.lesheng.auth.interfaces.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应封装
 *
 * @author xphu
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    
    private String errcode;
    private String errmsg;
    private T data;
    
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>("0", "success", null);
    }
    
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("0", "success", data);
    }
    
    public static <T> ApiResponse<T> success(String msg, T data) {
        return new ApiResponse<>("0", msg, data);
    }
    
    public static <T> ApiResponse<T> error(String errcode, String errmsg) {
        return new ApiResponse<>(errcode, errmsg, null);
    }
    
    public static <T> ApiResponse<T> error(String errmsg) {
        return new ApiResponse<>("1", errmsg, null);
    }
}