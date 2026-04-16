package com.carrental.common;

import lombok.Getter;

/**
 * 订单状态枚举
 * 统一管理订单状态定义和流转规则
 */
@Getter
public enum OrderStatus {

    PENDING_PAYMENT(0, "待支付"),
    PAID(1, "已支付/待审核"),
    RENTING(2, "租赁中"),
    RETURNED(3, "已归还"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus fromCode(int code) {
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new BusinessException("无效的订单状态: " + code);
    }

    /**
     * 检查是否可以从当前状态转换到目标状态
     */
    public boolean canTransitionTo(OrderStatus target) {
        switch (this) {
            case PENDING_PAYMENT:
                return target == PAID || target == CANCELLED;
            case PAID:
                return target == RENTING || target == CANCELLED;
            case RENTING:
                return target == RETURNED || target == CANCELLED;
            case RETURNED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }
}
