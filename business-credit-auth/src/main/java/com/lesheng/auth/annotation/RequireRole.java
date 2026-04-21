package com.lesheng.auth.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色访问控制注解
 * <p>
 * 可标注在Controller类或方法上。方法级别注解优先于类级别。
 * <p>
 * 使用示例：
 * <pre>
 * &#64;RequireRole("ADMIN")              // 需要ADMIN角色
 * &#64;RequireRole({"ADMIN", "OPERATOR"}) // 需要ADMIN或OPERATOR角色（默认任一匹配）
 * &#64;RequireRole(value = {"ADMIN", "OPERATOR"}, requireAll = true) // 需要同时拥有两个角色
 * </pre>
 *
 * @author xphu
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 角色编码数组 */
    String[] value();

    /** 是否要求拥有全部角色，默认false（任一匹配即可） */
    boolean requireAll() default false;
}
