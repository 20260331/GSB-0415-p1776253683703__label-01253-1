package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.AdminOnly;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.User;
import com.carrental.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/user", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表（仅管理员）
     */
    @AdminOnly
    @GetMapping("/list")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status) {
        IPage<User> page = userService.getUserList(current, size, keyword, role, status);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("更新成功", null);
    }

    /**
     * 更新用户状态（仅管理员）
     */
    @AdminOnly
    @PutMapping("/updateStatus")
    public Result<Void> updateUserStatus(@RequestParam Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 删除用户（仅管理员）
     */
    @AdminOnly
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 修改密码
     */
    @PutMapping("/changePassword")
    public Result<Void> changePassword(@RequestBody java.util.Map<String, String> params,
                                       javax.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }
}
