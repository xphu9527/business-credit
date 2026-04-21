package com.lesheng.auth.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户保存请求
 *
 * @author xphu
 */
@Data
public class UserSaveRequest {

    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 64, message = "用户名长度须在3-64字符之间")
    private String username;

    @Size(min = 6, max = 64, message = "密码长度须在6-64字符之间")
    private String password;

    @Size(max = 64, message = "昵称长度不能超过64字符")
    private String nickname;

    @Size(max = 128, message = "邮箱长度不能超过128字符")
    private String email;

    @Size(max = 20, message = "手机号长度不能超过20字符")
    private String phone;

    private Integer status;
}