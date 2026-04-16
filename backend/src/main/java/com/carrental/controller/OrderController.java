package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.AdminOnly;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.RentalOrder;
import com.carrental.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/order", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 分页查询订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<RentalOrder>> getOrderList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        // 如果是普通用户，只能查看自己的订单
        Integer role = (Integer) request.getAttribute("role");
        if (role != 0) {
            userId = (Long) request.getAttribute("userId");
        }

        IPage<RentalOrder> page = orderService.getOrderList(current, size, userId, status);
        return Result.success(PageResult.of(page));
    }

    /**
     * 订单统计（仅管理员）
     */
    @AdminOnly
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getOrderStatistics() {
        Map<String, Object> statistics = orderService.getOrderStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取订单趋势数据（仅管理员）
     */
    @AdminOnly
    @GetMapping("/trend")
    public Result<java.util.List<Map<String, Object>>> getOrderTrend() {
        java.util.List<Map<String, Object>> trend = orderService.getOrderTrend();
        return Result.success(trend);
    }

    /**
     * 获取分类订单统计（仅管理员）
     */
    @AdminOnly
    @GetMapping("/categoryStats")
    public Result<java.util.List<Map<String, Object>>> getCategoryOrderStats() {
        java.util.List<Map<String, Object>> stats = orderService.getCategoryOrderStats();
        return Result.success(stats);
    }

    /**
     * 获取订单详情（放在具体路径之后，避免路由冲突）
     */
    @GetMapping("/detail/{id}")
    public Result<RentalOrder> getOrderById(@PathVariable Long id) {
        RentalOrder order = orderService.getOrderById(id);
        return Result.success(order);
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<RentalOrder> createOrder(@RequestBody RentalOrder order, HttpServletRequest request) {
        // 设置当前用户ID
        Long userId = (Long) request.getAttribute("userId");
        order.setUserId(userId);

        RentalOrder newOrder = orderService.createOrder(order);
        return Result.success("订单创建成功", newOrder);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{id}")
    public Result<Void> payOrder(@PathVariable Long id, @RequestBody Map<String, Integer> paymentData) {
        Integer paymentMethod = paymentData.get("paymentMethod");
        orderService.payOrder(id, paymentMethod);
        return Result.success("支付成功", null);
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");

        // 管理员可以取消任何订单
        orderService.cancelOrder(id, role == 0 ? null : userId);
        return Result.success("订单已取消", null);
    }

    /**
     * 归还车辆（仅管理员）
     */
    @AdminOnly
    @PutMapping("/return/{id}")
    public Result<Void> returnVehicle(@PathVariable Long id) {
        orderService.returnVehicle(id);
        return Result.success("车辆已归还", null);
    }

    /**
     * 审核订单（仅管理员）
     */
    @AdminOnly
    @PutMapping("/approve/{id}")
    public Result<Void> approveOrder(@PathVariable Long id) {
        orderService.approveOrder(id);
        return Result.success("审核通过", null);
    }
}
