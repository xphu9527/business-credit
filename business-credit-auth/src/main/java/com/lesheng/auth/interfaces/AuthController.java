package com.lesheng.auth.interfaces;

import com.lesheng.auth.application.service.AuthAppService;
import com.lesheng.auth.domain.vo.LoginResponse;
import com.lesheng.auth.interfaces.request.LoginRequest;
import com.lesheng.auth.interfaces.request.RefreshTokenRequest;
import com.lesheng.auth.interfaces.request.RegisterRequest;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.controller.BaseController;
import com.lesheng.enums.ErrorCodeEnum;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author xphu
 */
@RestController
@RequestMapping(value = "/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController extends BaseController {

    private final AuthAppService authAppService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ErrorMsg register(@Valid @RequestBody RegisterRequest request) {
        authAppService.register(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ErrorMsg login(@Valid @RequestBody LoginRequest request) {
        LoginResponse loginResponse = authAppService.login(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), loginResponse);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ErrorMsg logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authAppService.logout(token);
        }
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg());
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public ErrorMsg refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse loginResponse = authAppService.refreshToken(request);
        return new ErrorMsg(ErrorCodeEnum.SUCCESS.code(), ErrorCodeEnum.SUCCESS.msg(), loginResponse);
    }
}
