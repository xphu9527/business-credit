package com.lesheng.auth.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 登录响应VO
 *
 * @author xphu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String accessToken;

    private String refreshToken;

    /** Access Token过期时间（秒） */
    private long expiresIn;

    private String tokenType;

    private String username;

    private List<String> roles;
}
