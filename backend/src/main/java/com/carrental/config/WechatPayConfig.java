package com.carrental.config;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 微信支付配置
 */
@Slf4j
@Data
@Component
public class WechatPayConfig {

    private String mchId;
    private String appId;
    private String apiV3Key;
    private String privateKey;
    private String serialNo;
    private String notifyUrl;
    private boolean enabled = false;

    private Config config;
    private NativePayService nativePayService;

    /**
     * 初始化微信支付配置
     */
    public void init(String mchId, String appId, String apiV3Key, String privateKey, String serialNo) {
        this.mchId = mchId;
        this.appId = appId;
        this.apiV3Key = apiV3Key;
        this.privateKey = privateKey;
        this.serialNo = serialNo;

        try {
            // 使用 RSAAutoCertificateConfig 自动获取微信支付平台证书
            this.config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(mchId)
                    .privateKey(privateKey)
                    .merchantSerialNumber(serialNo)
                    .apiV3Key(apiV3Key)
                    .build();

            this.nativePayService = new NativePayService.Builder().config(config).build();
            this.enabled = true;
            log.info("微信支付配置初始化成功");
        } catch (Exception e) {
            log.error("微信支付配置初始化失败: {}", e.getMessage());
            this.enabled = false;
            throw new RuntimeException("微信支付配置初始化失败: " + e.getMessage());
        }
    }

    /**
     * 测试连接
     */
    public boolean testConnection() {
        if (config == null) {
            return false;
        }
        try {
            // 尝试创建服务实例来验证配置
            new NativePayService.Builder().config(config).build();
            return true;
        } catch (Exception e) {
            log.error("微信支付连接测试失败: {}", e.getMessage());
            return false;
        }
    }
}
