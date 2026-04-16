package com.carrental.service;

import com.carrental.entity.User;
import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户注册
     */
    User register(User user);

    /**
     * 获取当前用户信息
     */
    User getCurrentUserInfo(Long userId);
}
