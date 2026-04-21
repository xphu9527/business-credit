package com.lesheng.auth.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lesheng.auth.domain.entity.SysUser;
import com.lesheng.auth.interfaces.request.UserSaveRequest;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import com.lesheng.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户管理应用服务
 *
 * @author xphu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserManageService {

    private final SysUserMapper sysUserMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public IPage<SysUser> getUserList(String username, String nickname, Integer status, Integer page, Integer size) {
        Page<SysUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(SysUser::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        return sysUserMapper.selectPage(pageParam, wrapper);
    }

    public SysUser getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }
        user.setPassword(null);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveUser(UserSaveRequest request) {
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USERNAME_EXISTS.code(),
                    ErrorCodeEnum.USERNAME_EXISTS.msg());
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(request.getStatus() != null ? request.getStatus() : 0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserSaveRequest request) {
        SysUser user = sysUserMapper.selectById(request.getId());
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }

        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
                        .ne(SysUser::getId, request.getId())
        );
        if (count > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.USERNAME_EXISTS.code(),
                    ErrorCodeEnum.USERNAME_EXISTS.msg());
        }

        user.setUsername(request.getUsername());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }
        sysUserMapper.deleteById(id);
    }
}