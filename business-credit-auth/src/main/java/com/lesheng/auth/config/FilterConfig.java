package com.lesheng.auth.config;

import com.lesheng.auth.filter.JwtAuthFilter;
import com.lesheng.auth.utils.JwtUtils;
import com.lesheng.mapper.*;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 过滤器配置
 *
 * @author xphu
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(
            JwtProperties jwtProperties,
            JwtUtils jwtUtils,
            SysUserMapper sysUserMapper,
            SysRoleMapper sysRoleMapper,
            TokenBlacklistMapper tokenBlacklistMapper,
            SysApiKeyMapper sysApiKeyMapper) {

        JwtAuthFilter filter = new JwtAuthFilter(
                jwtProperties, jwtUtils, sysUserMapper, sysRoleMapper,
                tokenBlacklistMapper, sysApiKeyMapper
        );

        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        registration.setName("jwtAuthFilter");
        return registration;
    }
}
