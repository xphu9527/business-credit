package com.lesheng.auth.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lesheng.auth.config.JwtProperties;
import com.lesheng.auth.domain.entity.*;
import com.lesheng.auth.domain.vo.LoginResponse;
import com.lesheng.auth.interfaces.request.LoginRequest;
import com.lesheng.auth.interfaces.request.RefreshTokenRequest;
import com.lesheng.auth.interfaces.request.RegisterRequest;
import com.lesheng.auth.utils.JwtUtils;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import com.lesheng.mapper.*;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证应用服务
 *
 * @author xphu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthAppService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final TokenBlacklistMapper tokenBlacklistMapper;
    private final JwtUtils jwtUtils;
    private final JwtProperties jwtProperties;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 检查用户名唯一性
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USERNAME_EXISTS.code(),
                    ErrorCodeEnum.USERNAME_EXISTS.msg());
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);

        // 分配默认USER角色
        SysRole defaultRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, "USER")
                        .eq(SysRole::getStatus, 0)
        );
        if (defaultRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            userRole.setCreateTime(LocalDateTime.now());
            sysUserRoleMapper.insert(userRole);
        }
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }

        // 检查用户状态
        if (user.getStatus() != 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_DISABLED.code(),
                    ErrorCodeEnum.USER_DISABLED.msg());
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ErrorCodeException(ErrorCodeEnum.PASSWORD_ERROR.code(),
                    ErrorCodeEnum.PASSWORD_ERROR.msg());
        }

        // 查询角色
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(user.getId());
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        // 生成Token
        String accessToken = jwtUtils.generateAccessToken(user.getId(), user.getUsername(), roleCodes);
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtProperties.getAccessTokenExpiry())
                .tokenType("Bearer")
                .username(user.getUsername())
                .roles(roleCodes)
                .build();
    }

    /**
     * 用户登出（将access token加入黑名单）
     */
    public void logout(String rawToken) {
        Claims claims = jwtUtils.parseToken(rawToken);
        Date expiration = jwtUtils.getExpiration(claims);

        TokenBlacklist blacklist = new TokenBlacklist();
        blacklist.setTokenHash(jwtUtils.getTokenHash(rawToken));
        blacklist.setUserId(jwtUtils.getUserId(claims));
        blacklist.setExpireTime(LocalDateTime.ofInstant(expiration.toInstant(), ZoneId.systemDefault()));
        blacklist.setCreateTime(LocalDateTime.now());
        tokenBlacklistMapper.insert(blacklist);
    }

    /**
     * 刷新Token
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        // 解析refresh token
        Claims claims;
        try {
            claims = jwtUtils.parseToken(request.getRefreshToken());
        } catch (ErrorCodeException e) {
            // 将token过期错误转换为refresh token专用错误
            if (ErrorCodeEnum.TOKEN_EXPIRED.code().equals(e.getErrcode())) {
                throw new ErrorCodeException(ErrorCodeEnum.REFRESH_TOKEN_EXPIRED.code(),
                        ErrorCodeEnum.REFRESH_TOKEN_EXPIRED.msg());
            }
            throw e;
        }

        // 验证token类型
        String tokenType = jwtUtils.getTokenType(claims);
        if (!JwtUtils.TOKEN_TYPE_REFRESH.equals(tokenType)) {
            throw new ErrorCodeException(ErrorCodeEnum.TOKEN_INVALID.code(),
                    "无效的刷新token！");
        }

        Long userId = jwtUtils.getUserId(claims);

        // 查询用户是否仍然有效
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }
        if (user.getStatus() != 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_DISABLED.code(),
                    ErrorCodeEnum.USER_DISABLED.msg());
        }

        // 重新查询最新角色
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(userId);
        List<String> roleCodes = roles.stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toList());

        // 生成新access token（refresh token不更换）
        String newAccessToken = jwtUtils.generateAccessToken(userId, user.getUsername(), roleCodes);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .expiresIn(jwtProperties.getAccessTokenExpiry())
                .tokenType("Bearer")
                .username(user.getUsername())
                .roles(roleCodes)
                .build();
    }
}
