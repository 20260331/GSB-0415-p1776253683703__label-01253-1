package com.carrental.common;

/**
 * 订单事件类型
 * 定义触发订单状态变更的事件
 */
public enum OrderEvent {

    /**
     * 创建订单
     */
    CREATE,

    /**
     * 支付成功
     */
    PAY_SUCCESS,

    /**
     * 审核通过
     */
    APPROVE,

    /**
     * 取消订单
     */
    CANCEL,

    /**
     * 归还车辆
     */
    RETURN_VEHICLE,

    /**
     * 退款
     */
    REFUND
}
