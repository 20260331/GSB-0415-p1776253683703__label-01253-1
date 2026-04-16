package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.RentalOrder;
import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 分页查询订单列表
     */
    IPage<RentalOrder> getOrderList(Integer current, Integer size, Long userId, Integer status);

    /**
     * 根据ID获取订单详情
     */
    RentalOrder getOrderById(Long id);

    /**
     * 创建订单
     */
    RentalOrder createOrder(RentalOrder order);

    /**
     * 支付订单
     */
    boolean payOrder(Long orderId, Integer paymentMethod);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 归还车辆
     */
    boolean returnVehicle(Long orderId);

    /**
     * 审核订单（管理员审核通过后进入租赁中状态）
     */
    boolean approveOrder(Long orderId);

    /**
     * 订单统计（管理员）
     */
    Map<String, Object> getOrderStatistics();

    /**
     * 获取最近7天订单趋势
     */
    java.util.List<Map<String, Object>> getOrderTrend();

    /**
     * 获取车辆分类订单统计
     */
    java.util.List<Map<String, Object>> getCategoryOrderStats();

    /**
     * 处理支付成功事件（供支付服务调用）
     * @param orderId 订单ID
     * @return 是否处理成功
     */
    boolean handlePaymentSuccess(Long orderId);

    /**
     * 处理退款事件（供支付服务调用）
     * @param orderId 订单ID
     * @return 是否处理成功
     */
    boolean handleRefund(Long orderId);
}
