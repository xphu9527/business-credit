package com.lesheng.auth.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lesheng.auth.domain.entity.SysRole;
import com.lesheng.auth.domain.entity.SysUserRole;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import com.lesheng.mapper.SysRoleMapper;
import com.lesheng.mapper.SysUserMapper;
import com.lesheng.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理应用服务
 *
 * @author xphu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleManageService {

    private final SysRoleMapper sysRoleMapper;
    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    public IPage<SysRole> getRoleList(String roleCode, String roleName, Integer status, Integer page, Integer size) {
        Page<SysRole> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleCode)) {
            wrapper.like(SysRole::getRoleCode, roleCode);
        }
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByDesc(SysRole::getCreateTime);
        return sysRoleMapper.selectPage(pageParam, wrapper);
    }

    public SysRole getRoleById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new ErrorCodeException(ErrorCodeEnum.RECORD_NOT_FOUND.code(),
                    ErrorCodeEnum.RECORD_NOT_FOUND.msg());
        }
        return role;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveRole(SysRole role) {
        Long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
        );
        if (count > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.RECORD_EXISTS.code(),
                    "角色编码已存在");
        }
        role.setStatus(role.getStatus() != null ? role.getStatus() : 0);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        sysRoleMapper.insert(role);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        SysRole existingRole = sysRoleMapper.selectById(role.getId());
        if (existingRole == null) {
            throw new ErrorCodeException(ErrorCodeEnum.RECORD_NOT_FOUND.code(),
                    ErrorCodeEnum.RECORD_NOT_FOUND.msg());
        }

        Long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .ne(SysRole::getId, role.getId())
        );
        if (count > 0) {
            throw new ErrorCodeException(ErrorCodeEnum.RECORD_EXISTS.code(),
                    "角色编码已存在");
        }

        role.setUpdateTime(LocalDateTime.now());
        sysRoleMapper.updateById(role);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new ErrorCodeException(ErrorCodeEnum.RECORD_NOT_FOUND.code(),
                    ErrorCodeEnum.RECORD_NOT_FOUND.msg());
        }
        sysRoleMapper.deleteById(id);
    }

    public List<SysRole> getAllRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 0);
        wrapper.orderByAsc(SysRole::getId);
        return sysRoleMapper.selectList(wrapper);
    }

    public List<SysRole> getRolesByUserId(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId)
        ).stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectBatchIds(roleIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        if (sysUserMapper.selectById(userId) == null) {
            throw new ErrorCodeException(ErrorCodeEnum.USER_NOT_FOUND.code(),
                    ErrorCodeEnum.USER_NOT_FOUND.msg());
        }

        sysUserRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId)
        );

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysRole role = sysRoleMapper.selectById(roleId);
                if (role == null || role.getStatus() != 0) {
                    continue;
                }
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreateTime(LocalDateTime.now());
                sysUserRoleMapper.insert(userRole);
            }
        }
    }

    public List<Long> getRoleIdsByUserId(Long userId) {
        return sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId)
        ).stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
    }
}