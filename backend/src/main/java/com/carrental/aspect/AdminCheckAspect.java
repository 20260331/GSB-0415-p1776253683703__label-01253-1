package com.carrental.aspect;

import com.carrental.common.AdminOnly;
import com.carrental.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 管理员权限校验切面
 */
@Slf4j
@Aspect
@Component
public class AdminCheckAspect {

    @Around("@annotation(adminOnly)")
    public Object checkAdmin(ProceedingJoinPoint joinPoint, AdminOnly adminOnly) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException(403, "无法获取请求信息");
        }

        HttpServletRequest request = attributes.getRequest();
        Integer role = (Integer) request.getAttribute("role");

        if (role == null || role != 0) {
            log.warn("非管理员尝试访问管理接口: {}", joinPoint.getSignature().getName());
            throw new BusinessException(403, "无权限访问，仅管理员可操作");
        }

        return joinPoint.proceed();
    }
}
