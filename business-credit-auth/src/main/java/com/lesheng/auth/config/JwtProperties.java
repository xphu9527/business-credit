package com.lesheng.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置属性
 *
 * @author xphu
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** 签名密钥 */
    private String secret;

    /** Access Token过期时间（秒），默认1小时 */
    private long accessTokenExpiry = 3600;

    /** Refresh Token过期时间（秒），默认30天 */
    private long refreshTokenExpiry = 2592000;

    /** 不需要认证的白名单路径，逗号分隔 */
    private String whiteList = "/auth/login,/auth/register,/auth/refresh";
}
