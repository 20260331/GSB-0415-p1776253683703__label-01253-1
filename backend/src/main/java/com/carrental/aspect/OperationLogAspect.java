package com.carrental.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.carrental.entity.OperationLog;
import com.carrental.mapper.OperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 操作日志AOP切面
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 定义切入点：拦截Controller层的增删改操作
     */
    @Pointcut("execution(* com.carrental.controller.*.*(..)) " +
            "&& (@annotation(org.springframework.web.bind.annotation.PostMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.PutMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public void operationLog() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("operationLog()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 执行目标方法
        Object result = joinPoint.proceed();
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 获取用户信息
                Long userId = (Long) request.getAttribute("userId");
                if (userId == null) {
                    return result; // 未登录的操作不记录
                }

                // 获取方法信息
                MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                String className = joinPoint.getTarget().getClass().getName();
                String methodName = signature.getName();
                
                // 获取请求参数
                Object[] args = joinPoint.getArgs();
                String params = "";
                if (args != null && args.length > 0) {
                    try {
                        params = JSONUtil.toJsonStr(args);
                        if (params.length() > 500) {
                            params = params.substring(0, 500) + "...";
                        }
                    } catch (Exception e) {
                        params = "参数序列化失败";
                    }
                }

                // 构建操作描述
                String operation = buildOperation(request.getMethod(), request.getRequestURI());
                
                // 创建日志记录
                OperationLog operationLog = new OperationLog();
                operationLog.setUserId(userId);
                operationLog.setModule(getModuleName(className));
                operationLog.setOperation(operation);
                operationLog.setMethod(className + "." + methodName);
                operationLog.setParams(params);
                operationLog.setIp(getIpAddress(request));

                // 异步保存日志（避免影响主业务）
                operationLogMapper.insert(operationLog);
                
                long endTime = System.currentTimeMillis();
                log.debug("操作日志记录成功: userId={}, operation={}, cost={}ms", 
                        userId, operation, (endTime - startTime));
            }
        } catch (Exception e) {
            log.error("操作日志记录失败", e);
        }
        
        return result;
    }

    /**
     * 构建操作描述
     */
    private String buildOperation(String method, String uri) {
        String operation = "";
        if (uri.contains("/add") || uri.contains("/create") || "POST".equals(method)) {
            operation = "新增";
        } else if (uri.contains("/update") || "PUT".equals(method)) {
            operation = "修改";
        } else if (uri.contains("/delete") || "DELETE".equals(method)) {
            operation = "删除";
        }
        
        if (uri.contains("/user")) {
            operation += "用户";
        } else if (uri.contains("/vehicle")) {
            operation += "车辆";
        } else if (uri.contains("/order")) {
            operation += "订单";
        }
        
        return StrUtil.isNotBlank(operation) ? operation : "操作";
    }

    /**
     * 获取模块名称
     */
    private String getModuleName(String className) {
        if (className.contains("UserController")) {
            return "用户管理";
        } else if (className.contains("VehicleController")) {
            return "车辆管理";
        } else if (className.contains("OrderController")) {
            return "订单管理";
        } else if (className.contains("AuthController")) {
            return "认证管理";
        }
        return "系统管理";
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}
