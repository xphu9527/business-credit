package com.lesheng.auth.filter;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lesheng.auth.config.JwtProperties;
import com.lesheng.auth.domain.entity.UserContext;
import com.lesheng.auth.domain.entity.SysApiKey;
import com.lesheng.auth.domain.entity.SysRole;
import com.lesheng.auth.domain.entity.SysUser;
import com.lesheng.auth.utils.JwtUtils;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import com.lesheng.mapper.SysApiKeyMapper;
import com.lesheng.mapper.SysRoleMapper;
import com.lesheng.mapper.SysUserMapper;
import com.lesheng.mapper.TokenBlacklistMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JWT认证过滤器
 * <p>
 * 支持两种认证方式：
 * 1. JWT Bearer Token (Authorization: Bearer xxx)
 * 2. API Key (X-Api-Key: ak_xxx)
 *
 * @author xphu
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter implements Filter {

    private final JwtProperties jwtProperties;
    private final JwtUtils jwtUtils;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final TokenBlacklistMapper tokenBlacklistMapper;
    private final SysApiKeyMapper sysApiKeyMapper;

    private Set<String> whiteListPaths;

    @Override
    public void init(FilterConfig filterConfig) {
        whiteListPaths = Arrays.stream(jwtProperties.getWhiteList().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        try {
            // 白名单路径直接放行
            String requestPath = request.getRequestURI();
            if (isWhiteListed(requestPath)) {
                chain.doFilter(request, response);
                return;
            }

            // 尝试JWT认证
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                authenticateByJwt(token);
                chain.doFilter(request, response);
                return;
            }

            // 尝试API Key认证
            String apiKey = request.getHeader("X-Api-Key");
            if (apiKey != null && !apiKey.isEmpty()) {
                authenticateByApiKey(apiKey);
                chain.doFilter(request, response);
                return;
            }

            // 两者均无，返回401
            writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    ErrorCodeEnum.UNAUTHORIZED.code(), ErrorCodeEnum.UNAUTHORIZED.msg());

        } catch (ErrorCodeException e) {
            int statusCode = resolveHttpStatus(e.getErrcode());
            writeErrorResponse(response, statusCode, e.getErrcode(), e.getMessage());
        } finally {
            UserContext.clear();
        }
    }

    /**
     * JWT认证流程
     */
    private void authenticateByJwt(String token) {
        // 解析token
        Claims claims = jwtUtils.parseToken(token);

        // 验证token类型必须是access
        String tokenType = jwtUtils.getTokenType(claims);
        if (!JwtUtils.TOKEN_TYPE_ACCESS.equals(tokenType)) {
            throw new ErrorCodeException(ErrorCodeEnum.TOKEN_INVALID.code(),
                    ErrorCodeEnum.TOKEN_INVALID.msg());
        }

        // 检查黑名单
        String tokenHash = jwtUtils.getTokenHash(token);
        if (tokenBlacklistMapper.countByTokenHash(tokenHash) > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.TOKEN_BLACKLISTED.code(),
                    ErrorCodeEnum.TOKEN_BLACKLISTED.msg());
        }

        // 验证用户状态
        Long userId = jwtUtils.getUserId(claims);
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }
        if (user.getStatus() != 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_DISABLED.code(),
                    ErrorCodeEnum.USER_DISABLED.msg());
        }

        // 设置用户上下文
        List<String> roles = jwtUtils.getRoles(claims);
        UserContext.setCurrentUser(new UserContext.LoginUser(
                userId, jwtUtils.getUsername(claims), roles, "JWT"
        ));
    }

    /**
     * API Key认证流程
     */
    private void authenticateByApiKey(String apiKey) {
        SysApiKey key = sysApiKeyMapper.selectOne(
                new LambdaQueryWrapper<SysApiKey>()
                        .eq(SysApiKey::getApiKey, apiKey)
        );

        if (key == null || key.getStatus() != 0) {
            throw new ErrorCodeException(ErrorCodeEnum.API_KEY_INVALID.code(),
                    ErrorCodeEnum.API_KEY_INVALID.msg());
        }

        // 检查过期
        if (key.getExpireTime() != null && key.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new ErrorCodeException(ErrorCodeEnum.API_KEY_INVALID.code(),
                    ErrorCodeEnum.API_KEY_INVALID.msg());
        }

        // 查询关联用户
        SysUser user = sysUserMapper.selectById(key.getUserId());
        if (user == null || user.getStatus() != 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_DISABLED.code(),
                    ErrorCodeEnum.USER_DISABLED.msg());
        }

        // 查询角色
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        // 更新最后使用时间
        key.setLastUsedTime(LocalDateTime.now());
        sysApiKeyMapper.updateById(key);

        // 设置用户上下文
        UserContext.setCurrentUser(new UserContext.LoginUser(
                user.getId(), user.getUsername(), roleCodes, "API_KEY"
        ));
    }

    private boolean isWhiteListed(String path) {
        return whiteListPaths.stream().anyMatch(path::startsWith);
    }

    private int resolveHttpStatus(String errorCode) {
        if (ErrorCodeEnum.FORBIDDEN.code().equals(errorCode)) {
            return HttpServletResponse.SC_FORBIDDEN;
        }
        return HttpServletResponse.SC_UNAUTHORIZED;
    }

    private void writeErrorResponse(HttpServletResponse response, int httpStatus,
                                     String errcode, String errmsg) throws IOException {
        response.setStatus(httpStatus);
        response.setContentType("application/json;charset=UTF-8");
        ErrorMsg errorMsg = new ErrorMsg(errcode, errmsg);
        response.getWriter().write(JSON.toJSONString(errorMsg));
    }

    @Override
    public void destroy() {
        // no-op
    }
}
