package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.Payment;

import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService {

    /**
     * 创建支付订单（生成预支付信息）
     * @param orderId 订单ID
     * @param paymentMethod 支付方式：1-微信，2-支付宝
     * @return 支付信息（包含二维码URL、支付单号等）
     */
    Map<String, Object> createPayment(Long orderId, Integer paymentMethod);

    /**
     * 查询支付状态
     * @param paymentNo 支付单号
     * @return 支付状态信息
     */
    Map<String, Object> queryPaymentStatus(String paymentNo);

    /**
     * 模拟支付成功（用于测试）
     * @param paymentNo 支付单号
     * @return 是否成功
     */
    boolean mockPaySuccess(String paymentNo);

    /**
     * 支付回调处理（真实环境由第三方调用）
     * @param paymentNo 支付单号
     * @param transactionId 第三方交易号
     * @return 是否处理成功
     */
    boolean handlePaymentCallback(String paymentNo, String transactionId);

    /**
     * 申请退款
     * @param orderId 订单ID
     * @param reason 退款原因
     * @return 退款结果
     */
    Map<String, Object> refund(Long orderId, String reason);

    /**
     * 分页查询支付记录
     */
    IPage<Payment> getPaymentList(Integer current, Integer size, Integer status, Integer paymentMethod);

    /**
     * 获取支付统计
     */
    Map<String, Object> getPaymentStats();

    /**
     * 获取支付配置
     */
    Map<String, Object> getPaymentConfig();

    /**
     * 保存支付配置
     */
    void savePaymentConfig(Map<String, Object> params);

    /**
     * 测试支付连接
     */
    Map<String, Object> testPaymentConnection(Map<String, Object> params);
}
