package com.carrental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付配置实体
 */
@Data
@TableName("payment_config")
public class PaymentConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 配置类型: wechat, alipay, mock
     */
    private String configType;
    
    /**
     * 配置键
     */
    private String configKey;
    
    /**
     * 配置值
     */
    private String configValue;
    
    /**
     * 是否启用
     */
    private Boolean enabled;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
