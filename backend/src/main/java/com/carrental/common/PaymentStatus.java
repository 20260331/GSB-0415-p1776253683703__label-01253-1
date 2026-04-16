package com.carrental.common;

import lombok.Getter;

/**
 * 支付状态枚举
 */
@Getter
public enum PaymentStatus {

    PENDING(0, "待支付"),
    SUCCESS(1, "已支付"),
    REFUND(2, "已退款");

    private final int code;
    private final String desc;

    PaymentStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PaymentStatus fromCode(int code) {
        for (PaymentStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new BusinessException("无效的支付状态: " + code);
    }

    public boolean canTransitionTo(PaymentStatus target) {
        switch (this) {
            case PENDING:
                return target == SUCCESS || target == REFUND;
            case SUCCESS:
                return target == REFUND;
            case REFUND:
                return false;
            default:
                return false;
        }
    }

    public boolean equalsCode(Integer code) {
        return code != null && this.code == code;
    }

    public static String getDescriptionByCode(Integer code) {
        if (code == null) return "未知";
        for (PaymentStatus status : values()) {
            if (status.code == code) {
                return status.desc;
            }
        }
        return "未知";
    }
}
