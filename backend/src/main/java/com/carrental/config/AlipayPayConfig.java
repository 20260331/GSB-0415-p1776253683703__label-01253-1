package com.carrental.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 支付宝配置
 */
@Slf4j
@Data
@Component
public class AlipayPayConfig {

    private String appId;
    private String privateKey;
    private String alipayPublicKey;
    private String signType = "RSA2";
    private String gateway = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private String notifyUrl;
    private boolean enabled = false;

    private AlipayClient alipayClient;

    /**
     * 初始化支付宝配置
     */
    public void init(String appId, String privateKey, String alipayPublicKey, String signType, String gateway) {
        this.appId = appId;
        this.privateKey = privateKey;
        this.alipayPublicKey = alipayPublicKey;
        this.signType = signType != null ? signType : "RSA2";
        this.gateway = gateway != null ? gateway : "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

        try {
            com.alipay.api.AlipayConfig alipayConfig = new com.alipay.api.AlipayConfig();
            alipayConfig.setServerUrl(this.gateway);
            alipayConfig.setAppId(this.appId);
            alipayConfig.setPrivateKey(this.privateKey);
            alipayConfig.setAlipayPublicKey(this.alipayPublicKey);
            alipayConfig.setFormat("json");
            alipayConfig.setCharset("UTF-8");
            alipayConfig.setSignType(this.signType);

            this.alipayClient = new DefaultAlipayClient(alipayConfig);
            this.enabled = true;
            log.info("支付宝配置初始化成功");
        } catch (AlipayApiException e) {
            log.error("支付宝配置初始化失败: {}", e.getMessage());
            this.enabled = false;
            throw new RuntimeException("支付宝配置初始化失败: " + e.getMessage());
        }
    }

    /**
     * 测试连接 - 通过查询一个不存在的订单来验证配置是否正确
     */
    public boolean testConnection() {
        if (alipayClient == null) {
            return false;
        }
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            // 查询一个不存在的订单号，如果配置正确会返回"交易不存在"而不是签名错误
            request.setBizContent("{\"out_trade_no\":\"TEST_CONNECTION_" + System.currentTimeMillis() + "\"}");
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            
            // 如果返回签名错误，说明配置有问题
            if (response.getSubCode() != null && response.getSubCode().contains("INVALID_SIGN")) {
                log.error("支付宝签名验证失败");
                return false;
            }
            
            // 返回 ACQ.TRADE_NOT_EXIST 说明配置正确，只是订单不存在
            // 返回 success 或其他业务错误都说明配置是正确的
            log.info("支付宝连接测试成功, code: {}, subCode: {}", response.getCode(), response.getSubCode());
            return true;
        } catch (AlipayApiException e) {
            log.error("支付宝连接测试失败: {}", e.getMessage());
            return false;
        }
    }
}
