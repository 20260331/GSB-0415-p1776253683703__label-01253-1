package com.carrental.common;

import lombok.extern.slf4j.Slf4j;

/**
 * 订单状态机
 * 统一管理订单状态流转规则
 * 这是订单状态推进的唯一、统一入口
 */
@Slf4j
public class OrderStateMachine {

    /**
     * 根据当前状态和事件，计算目标状态
     * @param currentStatus 当前订单状态
     * @param event 触发事件
     * @return 目标状态
     * @throws BusinessException 如果状态转换不合法
     */
    public static OrderStatus transition(OrderStatus currentStatus, OrderEvent event) {
        OrderStatus targetStatus = getTargetStatus(currentStatus, event);

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new BusinessException(
                String.format("订单状态转换不合法: 当前状态[%s]，事件[%s]，无法转换到[%s]",
                    currentStatus.getDesc(), event.name(), targetStatus.getDesc())
            );
        }

        log.debug("订单状态转换: {} -> {} (事件: {})",
            currentStatus.getDesc(), targetStatus.getDesc(), event.name());

        return targetStatus;
    }

    /**
     * 根据当前状态和事件获取目标状态
     */
    private static OrderStatus getTargetStatus(OrderStatus currentStatus, OrderEvent event) {
        switch (currentStatus) {
            case PENDING_PAYMENT:
                return handlePendingPaymentEvent(event);
            case PAID:
                return handlePaidEvent(event);
            case RENTING:
                return handleRentingEvent(event);
            default:
                throw new BusinessException(
                    String.format("当前状态[%s]不支持事件[%s]", currentStatus.getDesc(), event.name())
                );
        }
    }

    /**
     * 处理待支付状态的事件
     */
    private static OrderStatus handlePendingPaymentEvent(OrderEvent event) {
        switch (event) {
            case PAY_SUCCESS:
                return OrderStatus.PAID;
            case CANCEL:
                return OrderStatus.CANCELLED;
            default:
                throw new BusinessException("待支付订单仅支持支付成功或取消操作");
        }
    }

    /**
     * 处理已支付状态的事件
     */
    private static OrderStatus handlePaidEvent(OrderEvent event) {
        switch (event) {
            case APPROVE:
                return OrderStatus.RENTING;
            case CANCEL:
            case REFUND:
                return OrderStatus.CANCELLED;
            default:
                throw new BusinessException("已支付订单仅支持审核通过、取消或退款操作");
        }
    }

    /**
     * 处理租赁中状态的事件
     */
    private static OrderStatus handleRentingEvent(OrderEvent event) {
        switch (event) {
            case RETURN_VEHICLE:
                return OrderStatus.RETURNED;
            case REFUND:
                return OrderStatus.CANCELLED;
            default:
                throw new BusinessException("租赁中订单仅支持归还车辆或退款操作");
        }
    }

    /**
     * 检查是否可以执行某个操作
     */
    public static boolean canExecute(OrderStatus currentStatus, OrderEvent event) {
        try {
            OrderStatus targetStatus = getTargetStatus(currentStatus, event);
            return currentStatus.canTransitionTo(targetStatus);
        } catch (Exception e) {
            return false;
        }
    }
}
