package com.carrental.common;

import java.lang.annotation.*;

/**
 * 管理员权限注解
 * 标注此注解的方法只允许管理员访问
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AdminOnly {
}
