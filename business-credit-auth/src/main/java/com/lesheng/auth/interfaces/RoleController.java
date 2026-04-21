package com.lesheng.auth.interfaces;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lesheng.auth.application.service.RoleManageService;
import com.lesheng.auth.domain.entity.SysRole;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.controller.BaseController;
import com.lesheng.enums.ErrorCodeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 *
 * @author xphu
 */
@RestController
@RequestMapping(value = "/role")
@Slf4j
@RequiredArgsConstructor
public class RoleController extends BaseController {

    private final RoleManageService roleManageService;

    @GetMapping("/list")
    public ErrorMsg list(
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<SysRole> pageResult = roleManageService.getRoleList(roleCode, roleName, status, page, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("rows", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), result);
    }

    @GetMapping("/findById")
    public ErrorMsg findById(@RequestParam Long id) {
        SysRole role = roleManageService.getRoleById(id);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), role);
    }

    @PostMapping("/save")
    public ErrorMsg save(@RequestBody SysRole role) {
        roleManageService.saveRole(role);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @PostMapping("/update")
    public ErrorMsg update(@RequestBody SysRole role) {
        roleManageService.updateRole(role);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @PostMapping("/delete")
    public ErrorMsg delete(@RequestParam Long id) {
        roleManageService.deleteRole(id);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @GetMapping("/all")
    public ErrorMsg all() {
        List<SysRole> roles = roleManageService.getAllRoles();
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), roles);
    }

    @GetMapping("/userRoles")
    public ErrorMsg userRoles(@RequestParam Long userId) {
        List<SysRole> roles = roleManageService.getRolesByUserId(userId);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), roles);
    }

    @PostMapping("/assign")
    public ErrorMsg assign(@RequestParam Long userId, @RequestBody List<Long> roleIds) {
        roleManageService.assignRoles(userId, roleIds);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    @GetMapping("/userRoleIds")
    public ErrorMsg userRoleIds(@RequestParam Long userId) {
        List<Long> roleIds = roleManageService.getRoleIdsByUserId(userId);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), roleIds);
    }
}