package com.carrental.common;

import com.carrental.entity.RentalOrder;
import lombok.extern.slf4j.Slf4j;

/**
 * 订单状态机
 * 统一管理订单状态的流转规则，确保状态变更的一致性和可维护性
 */
@Slf4j
public class OrderStateMachine {

    /**
     * 订单状态枚举
     */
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

        public int getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }

        public static OrderStatus fromCode(int code) {
            for (OrderStatus status : values()) {
                if (status.code == code) {
                    return status;
                }
            }
            throw new BusinessException("无效的订单状态: " + code);
        }
    }

    /**
     * 订单状态变更事件
     */
    public enum OrderEvent {
        PAY_SUCCESS("支付成功"),
        APPROVE("审核通过"),
        RETURN_VEHICLE("归还车辆"),
        CANCEL("取消订单"),
        REFUND("退款");

        private final String desc;

        OrderEvent(String desc) {
            this.desc = desc;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 状态变更上下文
     */
    public static class StateTransitionContext {
        private final RentalOrder order;
        private final OrderEvent event;
        private final String operator;
        private final String remark;

        public StateTransitionContext(RentalOrder order, OrderEvent event, String operator) {
            this(order, event, operator, null);
        }

        public StateTransitionContext(RentalOrder order, OrderEvent event, String operator, String remark) {
            this.order = order;
            this.event = event;
            this.operator = operator;
            this.remark = remark;
        }

        public RentalOrder getOrder() {
            return order;
        }

        public OrderEvent getEvent() {
            return event;
        }

        public String getOperator() {
            return operator;
        }

        public String getRemark() {
            return remark;
        }
    }

    /**
     * 状态变更结果
     */
    public static class StateTransitionResult {
        private final boolean success;
        private final OrderStatus oldStatus;
        private final OrderStatus newStatus;
        private final String message;

        private StateTransitionResult(boolean success, OrderStatus oldStatus, OrderStatus newStatus, String message) {
            this.success = success;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.message = message;
        }

        public static StateTransitionResult success(OrderStatus oldStatus, OrderStatus newStatus) {
            return new StateTransitionResult(true, oldStatus, newStatus, "状态变更成功");
        }

        public static StateTransitionResult fail(OrderStatus currentStatus, String message) {
            return new StateTransitionResult(false, currentStatus, currentStatus, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public OrderStatus getOldStatus() {
            return oldStatus;
        }

        public OrderStatus getNewStatus() {
            return newStatus;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * 执行状态变更
     * @param context 状态变更上下文
     * @return 状态变更结果
     */
    public static StateTransitionResult transition(StateTransitionContext context) {
        RentalOrder order = context.getOrder();
        OrderEvent event = context.getEvent();
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());

        log.info("订单状态变更开始: orderId={}, 当前状态={}, 事件={}, 操作人={}",
                order.getId(), currentStatus.getDesc(), event.getDesc(), context.getOperator());

        StateTransitionResult result;

        switch (event) {
            case PAY_SUCCESS:
                result = handlePaySuccess(order, currentStatus);
                break;
            case APPROVE:
                result = handleApprove(order, currentStatus);
                break;
            case RETURN_VEHICLE:
                result = handleReturnVehicle(order, currentStatus);
                break;
            case CANCEL:
                result = handleCancel(order, currentStatus);
                break;
            case REFUND:
                result = handleRefund(order, currentStatus);
                break;
            default:
                result = StateTransitionResult.fail(currentStatus, "不支持的状态变更事件: " + event);
        }

        if (result.isSuccess()) {
            order.setStatus(result.getNewStatus().getCode());
            log.info("订单状态变更成功: orderId={}, {} -> {}",
                    order.getId(), result.getOldStatus().getDesc(), result.getNewStatus().getDesc());
        } else {
            log.warn("订单状态变更失败: orderId={}, 当前状态={}, 事件={}, 原因={}",
                    order.getId(), currentStatus.getDesc(), event.getDesc(), result.getMessage());
        }

        return result;
    }

    /**
     * 处理支付成功事件
     * 状态流转: 待支付 -> 已支付/待审核
     */
    private static StateTransitionResult handlePaySuccess(RentalOrder order, OrderStatus currentStatus) {
        if (currentStatus == OrderStatus.PENDING_PAYMENT) {
            return StateTransitionResult.success(currentStatus, OrderStatus.PAID);
        }
        return StateTransitionResult.fail(currentStatus,
                String.format("当前订单状态为[%s]，不允许支付操作", currentStatus.getDesc()));
    }

    /**
     * 处理审核通过事件
     * 状态流转: 已支付/待审核 -> 租赁中
     */
    private static StateTransitionResult handleApprove(RentalOrder order, OrderStatus currentStatus) {
        if (currentStatus == OrderStatus.PAID) {
            return StateTransitionResult.success(currentStatus, OrderStatus.RENTING);
        }
        if (currentStatus == OrderStatus.RENTING) {
            return StateTransitionResult.success(currentStatus, currentStatus);
        }
        return StateTransitionResult.fail(currentStatus,
                String.format("当前订单状态为[%s]，不允许审核操作", currentStatus.getDesc()));
    }

    /**
     * 处理归还车辆事件
     * 状态流转: 租赁中 -> 已归还
     */
    private static StateTransitionResult handleReturnVehicle(RentalOrder order, OrderStatus currentStatus) {
        if (currentStatus == OrderStatus.RENTING) {
            return StateTransitionResult.success(currentStatus, OrderStatus.RETURNED);
        }
        if (currentStatus == OrderStatus.RETURNED) {
            return StateTransitionResult.success(currentStatus, currentStatus);
        }
        return StateTransitionResult.fail(currentStatus,
                String.format("当前订单状态为[%s]，不允许归还车辆操作", currentStatus.getDesc()));
    }

    /**
     * 处理取消订单事件
     * 状态流转: 待支付 -> 已取消
     */
    private static StateTransitionResult handleCancel(RentalOrder order, OrderStatus currentStatus) {
        if (currentStatus == OrderStatus.PENDING_PAYMENT) {
            return StateTransitionResult.success(currentStatus, OrderStatus.CANCELLED);
        }
        if (currentStatus == OrderStatus.CANCELLED) {
            return StateTransitionResult.success(currentStatus, currentStatus);
        }
        return StateTransitionResult.fail(currentStatus,
                String.format("当前订单状态为[%s]，不允许取消订单操作", currentStatus.getDesc()));
    }

    /**
     * 处理退款事件
     * 状态流转: 已支付/待审核 或 租赁中 -> 已取消
     */
    private static StateTransitionResult handleRefund(RentalOrder order, OrderStatus currentStatus) {
        if (currentStatus == OrderStatus.PAID || currentStatus == OrderStatus.RENTING) {
            return StateTransitionResult.success(currentStatus, OrderStatus.CANCELLED);
        }
        if (currentStatus == OrderStatus.CANCELLED) {
            return StateTransitionResult.success(currentStatus, currentStatus);
        }
        return StateTransitionResult.fail(currentStatus,
                String.format("当前订单状态为[%s]，不允许退款操作", currentStatus.getDesc()));
    }

    /**
     * 检查是否可以进行支付
     */
    public static boolean canPay(RentalOrder order) {
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        return status == OrderStatus.PENDING_PAYMENT;
    }

    /**
     * 检查是否可以取消订单
     */
    public static boolean canCancel(RentalOrder order) {
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        return status == OrderStatus.PENDING_PAYMENT;
    }

    /**
     * 检查是否可以审核订单
     */
    public static boolean canApprove(RentalOrder order) {
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        return status == OrderStatus.PAID;
    }

    /**
     * 检查是否可以归还车辆
     */
    public static boolean canReturnVehicle(RentalOrder order) {
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        return status == OrderStatus.RENTING;
    }

    /**
     * 检查是否可以退款
     */
    public static boolean canRefund(RentalOrder order) {
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        return status == OrderStatus.PAID || status == OrderStatus.RENTING;
    }
}
