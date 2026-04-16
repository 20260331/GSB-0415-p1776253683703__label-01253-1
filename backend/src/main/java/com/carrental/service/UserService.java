package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 分页查询用户列表
     */
    IPage<User> getUserList(Integer current, Integer size, String keyword, Integer role, Integer status);

    /**
     * 根据ID获取用户详情
     */
    User getUserById(Long id);

    /**
     * 更新用户信息
     */
    boolean updateUser(User user);

    /**
     * 更新用户状态
     */
    boolean updateUserStatus(Long id, Integer status);

    /**
     * 删除用户
     */
    boolean deleteUser(Long id);

    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);
}
