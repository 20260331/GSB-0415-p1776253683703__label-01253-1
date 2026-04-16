package com.carrental.controller;

import com.carrental.common.Result;
import com.carrental.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 支付控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/payment", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * 获取支付配置
     */
    @GetMapping("/config")
    public Result<Map<String, Object>> getPaymentConfig() {
        Map<String, Object> config = paymentService.getPaymentConfig();
        return Result.success(config);
    }

    /**
     * 保存支付配置
     */
    @PostMapping("/config")
    public Result<Void> savePaymentConfig(@RequestBody Map<String, Object> params) {
        paymentService.savePaymentConfig(params);
        return Result.success("保存成功", null);
    }

    /**
     * 测试支付连接
     */
    @PostMapping("/config/test")
    public Result<Map<String, Object>> testPaymentConnection(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = paymentService.testPaymentConnection(params);
        return Result.success(result);
    }

    /**
     * 创建支付订单（获取支付二维码）
     */
    @PostMapping("/create")
    public Result<Map<String, Object>> createPayment(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        Integer paymentMethod = Integer.valueOf(params.get("paymentMethod").toString());
        Map<String, Object> result = paymentService.createPayment(orderId, paymentMethod);
        return Result.success(result);
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status/{paymentNo}")
    public Result<Map<String, Object>> queryPaymentStatus(@PathVariable String paymentNo) {
        Map<String, Object> result = paymentService.queryPaymentStatus(paymentNo);
        return Result.success(result);
    }

    /**
     * 模拟支付成功（仅模拟模式可用）
     */
    @PostMapping("/mock/success/{paymentNo}")
    public Result<Void> mockPaySuccess(@PathVariable String paymentNo) {
        paymentService.mockPaySuccess(paymentNo);
        return Result.success("支付成功", null);
    }

    /**
     * 支付回调（真实环境由第三方支付平台调用）
     * 微信支付回调地址示例
     */
    @PostMapping("/callback/wechat")
    public String wechatCallback(@RequestBody String xmlData) {
        // 真实环境：解析微信回调XML，验证签名，处理支付结果
        // WechatPayNotify notify = WechatPayUtil.parseNotify(xmlData);
        // if (notify.isValid()) {
        //     paymentService.handlePaymentCallback(notify.getOutTradeNo(), notify.getTransactionId());
        // }
        log.info("收到微信支付回调: {}", xmlData);
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
    }

    /**
     * 支付宝回调
     */
    @PostMapping("/callback/alipay")
    public String alipayCallback(@RequestParam Map<String, String> params) {
        // 真实环境：验证支付宝签名，处理支付结果
        // if (AlipayUtil.verifySign(params)) {
        //     String paymentNo = params.get("out_trade_no");
        //     String tradeNo = params.get("trade_no");
        //     paymentService.handlePaymentCallback(paymentNo, tradeNo);
        // }
        log.info("收到支付宝回调: {}", params);
        return "success";
    }

    /**
     * 申请退款
     */
    @PostMapping("/refund")
    public Result<Map<String, Object>> refund(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        String reason = params.get("reason") != null ? params.get("reason").toString() : "";
        Map<String, Object> result = paymentService.refund(orderId, reason);
        return Result.success(result);
    }

    /**
     * 分页查询支付记录
     */
    @GetMapping("/list")
    public Result<com.carrental.common.PageResult<com.carrental.entity.Payment>> getPaymentList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer paymentMethod) {
        com.baomidou.mybatisplus.core.metadata.IPage<com.carrental.entity.Payment> page = 
                paymentService.getPaymentList(current, size, status, paymentMethod);
        return Result.success(com.carrental.common.PageResult.of(page));
    }

    /**
     * 获取支付统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getPaymentStats() {
        Map<String, Object> stats = paymentService.getPaymentStats();
        return Result.success(stats);
    }
}
