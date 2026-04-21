package com.lesheng.auth.interceptor;

import com.lesheng.auth.annotation.RequireRole;
import com.lesheng.auth.domain.entity.UserContext;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/**
 * 角色权限拦截器
 * <p>
 * 检查Controller方法/类上的{@link RequireRole}注解，
 * 验证当前用户是否拥有所需角色。
 *
 * @author xphu
 */
@Slf4j
@Component
public class RoleCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 方法级别注解优先于类级别
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 无注解则放行
        if (requireRole == null) {
            return true;
        }

        // 获取当前用户
        UserContext.LoginUser currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            throw new ErrorCodeException(ErrorCodeEnum.UNAUTHORIZED.code(),
                    ErrorCodeEnum.UNAUTHORIZED.msg());
        }

        // 角色匹配
        List<String> userRoles = currentUser.getRoles();
        String[] requiredRoles = requireRole.value();
        boolean requireAll = requireRole.requireAll();

        boolean hasPermission;
        if (requireAll) {
            // 要求拥有全部角色
            hasPermission = userRoles.containsAll(Arrays.asList(requiredRoles));
        } else {
            // 任一角色匹配即可
            hasPermission = Arrays.stream(requiredRoles)
                    .anyMatch(userRoles::contains);
        }

        if (!hasPermission) {
            log.warn("用户 {} 角色 {} 不满足要求 {}", currentUser.getUsername(), userRoles, Arrays.toString(requiredRoles));
            throw new ErrorCodeException(ErrorCodeEnum.FORBIDDEN.code(),
                    ErrorCodeEnum.FORBIDDEN.msg());
        }

        return true;
    }
}
