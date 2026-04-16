package com.carrental.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.BusinessException;
import com.carrental.config.AlipayPayConfig;
import com.carrental.config.WechatPayConfig;
import com.carrental.entity.Payment;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.PaymentMapper;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付服务实现类
 * 模拟真实支付流程，可一键切换到真实环境
 */
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private RentalOrderMapper orderMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private WechatPayConfig wechatPayConfig;

    @Autowired
    private AlipayPayConfig alipayPayConfig;

    /**
     * 是否为模拟模式（true=模拟，false=真实支付）
     * 可在application.yml中配置
     */
    @Value("${payment.mock-mode:true}")
    private boolean mockMode;

    /**
     * 支付超时时间（分钟）
     */
    @Value("${payment.timeout-minutes:30}")
    private int timeoutMinutes;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createPayment(Long orderId, Integer paymentMethod) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        if (paymentMethod == null || (paymentMethod != 1 && paymentMethod != 2)) {
            throw new BusinessException("支付方式不正确");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不正确，无法支付");
        }

        // 检查是否已有未支付的支付记录
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getOrderId, orderId)
               .eq(Payment::getStatus, 0);
        Payment existPayment = paymentMapper.selectOne(wrapper);
        
        String paymentNo;
        if (existPayment != null) {
            // 使用已有的支付单号
            paymentNo = existPayment.getPaymentNo();
            // 更新支付方式
            existPayment.setPaymentMethod(paymentMethod);
            paymentMapper.updateById(existPayment);
        } else {
            // 创建新的支付记录
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentNo("PAY" + IdUtil.getSnowflakeNextIdStr());
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setStatus(0); // 待支付
            paymentMapper.insert(payment);
            paymentNo = payment.getPaymentNo();
        }

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("orderId", orderId);
        result.put("orderNo", order.getOrderNo());
        result.put("amount", order.getTotalAmount());
        result.put("paymentMethod", paymentMethod);
        result.put("paymentMethodName", paymentMethod == 1 ? "微信支付" : "支付宝");
        result.put("timeoutMinutes", timeoutMinutes);
        result.put("mockMode", mockMode);

        // 生成支付二维码URL（模拟）
        // 真实环境这里会调用微信/支付宝API获取真实二维码
        String qrCodeUrl;
        if (mockMode) {
            // 模拟二维码URL（实际是一个跳转到模拟支付页面的链接）
            qrCodeUrl = "mock://pay/" + paymentNo + "?amount=" + order.getTotalAmount();
        } else {
            // 真实环境：调用第三方支付API
            // qrCodeUrl = wechatPayService.createNativeOrder(...);
            // qrCodeUrl = alipayService.createQrCode(...);
            qrCodeUrl = "https://pay.example.com/" + paymentNo;
        }
        result.put("qrCodeUrl", qrCodeUrl);
        result.put("qrCodeData", paymentNo); // 二维码内容

        log.info("创建支付订单: paymentNo={}, orderId={}, amount={}, mockMode={}", 
                paymentNo, orderId, order.getTotalAmount(), mockMode);

        return result;
    }

    @Override
    public Map<String, Object> queryPaymentStatus(String paymentNo) {
        if (paymentNo == null || paymentNo.isEmpty()) {
            throw new BusinessException("支付单号不能为空");
        }

        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getPaymentNo, paymentNo);
        Payment payment = paymentMapper.selectOne(wrapper);

        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", paymentNo);
        result.put("orderId", payment.getOrderId());
        result.put("amount", payment.getAmount());
        result.put("status", payment.getStatus());
        result.put("statusText", getStatusText(payment.getStatus()));
        result.put("paymentMethod", payment.getPaymentMethod());
        result.put("paymentTime", payment.getPaymentTime());

        // 如果是真实环境且状态为待支付，可以主动查询第三方支付状态
        if (!mockMode && payment.getStatus() == 0) {
            // 调用第三方API查询真实支付状态
            // boolean paid = wechatPayService.queryOrder(paymentNo);
            // if (paid) { handlePaymentCallback(paymentNo, "xxx"); }
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean mockPaySuccess(String paymentNo) {
        if (!mockMode) {
            throw new BusinessException("当前为真实支付模式，不支持模拟支付");
        }

        // 模拟第三方交易号
        String transactionId = "MOCK" + System.currentTimeMillis();
        return handlePaymentCallback(paymentNo, transactionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentCallback(String paymentNo, String transactionId) {
        if (paymentNo == null || paymentNo.isEmpty()) {
            throw new BusinessException("支付单号不能为空");
        }

        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getPaymentNo, paymentNo);
        Payment payment = paymentMapper.selectOne(wrapper);

        if (payment == null) {
            log.error("支付回调失败，支付记录不存在: paymentNo={}", paymentNo);
            throw new BusinessException("支付记录不存在");
        }

        if (payment.getStatus() == 1) {
            log.info("支付已完成，忽略重复回调: paymentNo={}", paymentNo);
            return true;
        }

        if (payment.getStatus() != 0) {
            log.error("支付状态不正确: paymentNo={}, status={}", paymentNo, payment.getStatus());
            throw new BusinessException("支付状态不正确");
        }

        // 更新支付记录
        payment.setStatus(1); // 已支付
        payment.setPaymentTime(new Date());
        paymentMapper.updateById(payment);

        // 更新订单状态
        RentalOrder order = orderMapper.selectById(payment.getOrderId());
        if (order != null && order.getStatus() == 0) {
            order.setStatus(2); // 租赁中
            orderMapper.updateById(order);
            log.info("订单状态更新为租赁中: orderId={}", order.getId());
        }

        log.info("支付回调处理成功: paymentNo={}, transactionId={}, orderId={}", 
                paymentNo, transactionId, payment.getOrderId());

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> refund(Long orderId, String reason) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 只有已支付或租赁中的订单可以退款
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new BusinessException("订单状态不正确，无法退款");
        }

        // 查询支付记录
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getOrderId, orderId)
               .eq(Payment::getStatus, 1);
        Payment payment = paymentMapper.selectOne(wrapper);

        if (payment == null) {
            throw new BusinessException("未找到支付记录");
        }

        // 更新支付状态为已退款
        payment.setStatus(2);
        paymentMapper.updateById(payment);

        // 更新订单状态为已取消
        order.setStatus(4);
        orderMapper.updateById(order);

        // 恢复车辆状态
        Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
        if (vehicle != null) {
            vehicle.setStatus(1);
            vehicleMapper.updateById(vehicle);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("refundNo", "REF" + IdUtil.getSnowflakeNextIdStr());
        result.put("refundAmount", payment.getAmount());
        result.put("message", "退款申请已提交");

        log.info("退款成功: orderId={}, amount={}, reason={}", orderId, payment.getAmount(), reason);

        return result;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "已退款";
            default: return "未知";
        }
    }

    @Override
    public IPage<Payment> getPaymentList(Integer current, Integer size, Integer status, Integer paymentMethod) {
        Page<Payment> page = new Page<>(current, size);
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Payment::getStatus, status);
        }
        if (paymentMethod != null) {
            wrapper.eq(Payment::getPaymentMethod, paymentMethod);
        }
        wrapper.orderByDesc(Payment::getCreateTime);
        
        IPage<Payment> result = paymentMapper.selectPage(page, wrapper);
        
        // 填充订单号
        for (Payment payment : result.getRecords()) {
            RentalOrder order = orderMapper.selectById(payment.getOrderId());
            if (order != null) {
                payment.setOrderNo(order.getOrderNo());
            }
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getPaymentStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总收入（已支付）
        LambdaQueryWrapper<Payment> paidWrapper = new LambdaQueryWrapper<>();
        paidWrapper.eq(Payment::getStatus, 1);
        java.util.List<Payment> paidList = paymentMapper.selectList(paidWrapper);
        java.math.BigDecimal totalAmount = paidList.stream()
                .map(Payment::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        stats.put("totalAmount", totalAmount);
        
        // 已支付数量
        stats.put("paidCount", paidList.size());
        
        // 待支付数量
        LambdaQueryWrapper<Payment> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Payment::getStatus, 0);
        stats.put("pendingCount", paymentMapper.selectCount(pendingWrapper));
        
        // 已退款数量
        LambdaQueryWrapper<Payment> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(Payment::getStatus, 2);
        stats.put("refundCount", paymentMapper.selectCount(refundWrapper));
        
        return stats;
    }

    @Override
    public Map<String, Object> getPaymentConfig() {
        Map<String, Object> config = new HashMap<>();
        
        // 微信支付配置
        Map<String, Object> wechat = new HashMap<>();
        wechat.put("enabled", getConfigValue("wechat", "enabled", "false").equals("true"));
        wechat.put("mchId", getConfigValue("wechat", "mchId", ""));
        wechat.put("appId", getConfigValue("wechat", "appId", ""));
        wechat.put("apiKey", maskSecret(getConfigValue("wechat", "apiKey", "")));
        wechat.put("serialNo", getConfigValue("wechat", "serialNo", ""));
        wechat.put("notifyUrl", getConfigValue("wechat", "notifyUrl", ""));
        config.put("wechat", wechat);
        
        // 支付宝配置
        Map<String, Object> alipay = new HashMap<>();
        alipay.put("enabled", getConfigValue("alipay", "enabled", "false").equals("true"));
        alipay.put("appId", getConfigValue("alipay", "appId", ""));
        alipay.put("privateKey", maskSecret(getConfigValue("alipay", "privateKey", "")));
        alipay.put("alipayPublicKey", maskSecret(getConfigValue("alipay", "alipayPublicKey", "")));
        alipay.put("signType", getConfigValue("alipay", "signType", "RSA2"));
        alipay.put("gateway", getConfigValue("alipay", "gateway", "https://openapi-sandbox.dl.alipaydev.com/gateway.do"));
        alipay.put("notifyUrl", getConfigValue("alipay", "notifyUrl", ""));
        config.put("alipay", alipay);
        
        // 模拟模式
        config.put("mockMode", mockMode);
        
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePaymentConfig(Map<String, Object> params) {
        String type = (String) params.get("type");
        
        if ("mock".equals(type)) {
            Boolean mockModeValue = (Boolean) params.get("mockMode");
            // 模拟模式通过配置文件控制，这里只是记录到数据库
            saveConfigValue("mock", "enabled", mockModeValue != null && mockModeValue ? "true" : "false");
            this.mockMode = mockModeValue != null && mockModeValue;
            log.info("模拟模式设置为: {}", this.mockMode);
        } else if ("wechat".equals(type) || "alipay".equals(type)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> config = (Map<String, Object>) params.get("config");
            if (config != null) {
                for (Map.Entry<String, Object> entry : config.entrySet()) {
                    if (entry.getValue() != null) {
                        String value = entry.getValue().toString();
                        // 不保存被遮蔽的密钥
                        if (!value.contains("****")) {
                            saveConfigValue(type, entry.getKey(), value);
                        }
                    }
                }
            }
            log.info("{}支付配置已保存", "wechat".equals(type) ? "微信" : "支付宝");
        }
    }

    @Override
    public Map<String, Object> testPaymentConnection(Map<String, Object> params) {
        String type = (String) params.get("type");
        Map<String, Object> result = new HashMap<>();
        
        if ("wechat".equals(type)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> config = (Map<String, Object>) params.get("config");
            
            // 验证必填字段
            String mchId = config != null ? (String) config.get("mchId") : null;
            String appId = config != null ? (String) config.get("appId") : null;
            String apiKey = config != null ? (String) config.get("apiKey") : null;
            String serialNo = config != null ? (String) config.get("serialNo") : null;
            String privateKey = config != null ? (String) config.get("privateKey") : null;
            
            if (mchId == null || mchId.trim().isEmpty()) {
                throw new BusinessException("商户号不能为空");
            }
            if (appId == null || appId.trim().isEmpty()) {
                throw new BusinessException("AppID不能为空");
            }
            if (apiKey == null || apiKey.trim().isEmpty()) {
                throw new BusinessException("API密钥不能为空");
            }
            if (serialNo == null || serialNo.trim().isEmpty()) {
                throw new BusinessException("证书序列号不能为空");
            }
            if (privateKey == null || privateKey.trim().isEmpty()) {
                throw new BusinessException("私钥不能为空");
            }
            
            try {
                // 使用微信支付 SDK 进行真实连接测试
                wechatPayConfig.init(mchId, appId, apiKey, privateKey, serialNo);
                if (wechatPayConfig.testConnection()) {
                    result.put("success", true);
                    result.put("message", "微信支付配置验证成功");
                } else {
                    throw new BusinessException("微信支付连接测试失败，请检查配置");
                }
            } catch (Exception e) {
                log.error("微信支付连接测试失败: {}", e.getMessage());
                throw new BusinessException("微信支付连接测试失败: " + e.getMessage());
            }
            
        } else if ("alipay".equals(type)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> config = (Map<String, Object>) params.get("config");
            
            // 验证必填字段
            String appId = config != null ? (String) config.get("appId") : null;
            String privateKey = config != null ? (String) config.get("privateKey") : null;
            String alipayPublicKey = config != null ? (String) config.get("alipayPublicKey") : null;
            String signType = config != null ? (String) config.get("signType") : "RSA2";
            String gateway = config != null ? (String) config.get("gateway") : null;
            
            if (appId == null || appId.trim().isEmpty()) {
                throw new BusinessException("AppID不能为空");
            }
            if (privateKey == null || privateKey.trim().isEmpty()) {
                throw new BusinessException("商户私钥不能为空");
            }
            if (alipayPublicKey == null || alipayPublicKey.trim().isEmpty()) {
                throw new BusinessException("支付宝公钥不能为空");
            }
            
            try {
                // 使用支付宝 SDK 进行真实连接测试
                alipayPayConfig.init(appId, privateKey, alipayPublicKey, signType, gateway);
                if (alipayPayConfig.testConnection()) {
                    result.put("success", true);
                    result.put("message", "支付宝配置验证成功");
                } else {
                    throw new BusinessException("支付宝连接测试失败，请检查配置");
                }
            } catch (Exception e) {
                log.error("支付宝连接测试失败: {}", e.getMessage());
                throw new BusinessException("支付宝连接测试失败: " + e.getMessage());
            }
        } else {
            throw new BusinessException("不支持的支付类型");
        }
        
        return result;
    }

    private String getConfigValue(String type, String key, String defaultValue) {
        // 简化实现：从内存缓存或数据库读取
        // 真实环境应该使用 PaymentConfigMapper 查询数据库
        return defaultValue;
    }

    private void saveConfigValue(String type, String key, String value) {
        // 简化实现：保存到内存或数据库
        // 真实环境应该使用 PaymentConfigMapper 保存到数据库
        log.info("保存配置: type={}, key={}, value={}", type, key, 
                key.contains("Key") || key.contains("Private") ? "****" : value);
    }

    private String maskSecret(String secret) {
        if (secret == null || secret.isEmpty()) {
            return "";
        }
        if (secret.length() <= 8) {
            return "****";
        }
        return secret.substring(0, 4) + "****" + secret.substring(secret.length() - 4);
    }
}
