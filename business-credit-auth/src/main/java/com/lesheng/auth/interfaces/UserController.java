package com.lesheng.auth.interfaces;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lesheng.auth.application.service.RoleManageService;
import com.lesheng.auth.application.service.UserManageService;
import com.lesheng.auth.domain.entity.SysRole;
import com.lesheng.auth.domain.entity.SysUser;
import com.lesheng.auth.interfaces.request.UserSaveRequest;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.controller.BaseController;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.mapper.SysUserRoleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 *
 * @author xphu
 */
@RestController
@RequestMapping(value = "/user")
@Slf4j
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final UserManageService userManageService;
    private final RoleManageService roleManageService;
    private final SysUserRoleMapper sysUserRoleMapper;

    @GetMapping("/list")
    public ErrorMsg list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<SysUser> pageResult = userManageService.getUserList(username, nickname, status, page, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("rows", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), result);
    }

    @GetMapping("/findById")
    public ErrorMsg findById(@RequestParam Long id) {
        SysUser user = userManageService.getUserById(id);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), user);
    }

    @PostMapping("/save")
    public ErrorMsg save(@Valid @RequestBody UserSaveRequest request) {
        userManageService.saveUser(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @PostMapping("/update")
    public ErrorMsg update(@Valid @RequestBody UserSaveRequest request) {
        userManageService.updateUser(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @PostMapping("/delete")
    public ErrorMsg delete(@RequestParam Long id) {
        userManageService.deleteUser(id);
        sysUserRoleMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.lesheng.auth.domain.entity.SysUserRole>()
                        .eq(com.lesheng.auth.domain.entity.SysUserRole::getUserId, id)
        );
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @GetMapping("/userRoles")
    public ErrorMsg userRoles(@RequestParam Long userId) {
        List<SysRole> roles = roleManageService.getRolesByUserId(userId);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), roles);
    }
}