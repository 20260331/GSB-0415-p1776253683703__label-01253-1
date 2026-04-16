package com.carrental.common;

import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.VehicleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 订单状态机
 * 统一管理订单状态流转规则，所有订单状态变更必须通过此类处理
 */
@Slf4j
@Component
public class OrderStatusMachine {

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

        public static OrderStatus of(int code) {
            for (OrderStatus status : values()) {
                if (status.code == code) {
                    return status;
                }
            }
            throw new BusinessException("未知订单状态: " + code);
        }
    }

    /**
     * 订单事件枚举
     */
    public enum OrderEvent {
        PAY_SUCCESS,
        ADMIN_APPROVE,
        CANCEL,
        RETURN_VEHICLE,
        REFUND
    }

    @Autowired
    private RentalOrderMapper orderMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    /**
     * 处理订单事件，驱动状态流转
     * @param orderId 订单ID
     * @param event 事件类型
     * @return 是否流转成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean processEvent(Long orderId, OrderEvent event) {
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderStatus currentStatus = OrderStatus.of(order.getStatus());
        OrderStatus targetStatus = getTargetStatus(currentStatus, event);

        log.info("订单状态流转: orderId={}, currentStatus={}, event={}, targetStatus={}",
                orderId, currentStatus.getDesc(), event, targetStatus.getDesc());

        // 更新订单状态
        order.setStatus(targetStatus.getCode());
        orderMapper.updateById(order);

        // 处理状态流转后的联动操作
        handlePostStatusChange(order, currentStatus, targetStatus, event);

        return true;
    }

    /**
     * 根据当前状态和事件获取目标状态
     */
    private OrderStatus getTargetStatus(OrderStatus currentStatus, OrderEvent event) {
        switch (currentStatus) {
            case PENDING_PAYMENT:
                switch (event) {
                    case PAY_SUCCESS:
                        return OrderStatus.PAID;
                    case CANCEL:
                        return OrderStatus.CANCELLED;
                    default:
                        throw new BusinessException(String.format("待支付状态下不支持%s操作", event));
                }
            case PAID:
                switch (event) {
                    case ADMIN_APPROVE:
                        return OrderStatus.RENTING;
                    case REFUND:
                        return OrderStatus.CANCELLED;
                    default:
                        throw new BusinessException(String.format("已支付状态下不支持%s操作", event));
                }
            case RENTING:
                switch (event) {
                    case RETURN_VEHICLE:
                        return OrderStatus.RETURNED;
                    case REFUND:
                        return OrderStatus.CANCELLED;
                    default:
                        throw new BusinessException(String.format("租赁中状态下不支持%s操作", event));
                }
            case RETURNED:
            case CANCELLED:
                throw new BusinessException(String.format("%s状态下无法进行任何操作", currentStatus.getDesc()));
            default:
                throw new BusinessException("未知订单状态");
        }
    }

    /**
     * 处理状态变更后的联动操作
     */
    private void handlePostStatusChange(RentalOrder order, OrderStatus fromStatus, OrderStatus toStatus, OrderEvent event) {
        switch (toStatus) {
            case CANCELLED:
            case RETURNED:
                // 订单结束，恢复车辆状态为可租赁
                Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
                if (vehicle != null) {
                    vehicle.setStatus(1); // 可租赁
                    vehicleMapper.updateById(vehicle);
                    log.info("车辆状态已恢复为可租赁: orderId={}, vehicleId={}", order.getId(), vehicle.getId());
                }
                break;
            case RENTING:
                // 审核通过，车辆状态保持已租出（创建订单时已设置）
                log.info("订单已进入租赁状态: orderId={}", order.getId());
                break;
            default:
                // 其他状态不需要额外联动操作
                break;
        }
    }

    /**
     * 校验订单状态是否允许指定操作
     */
    public boolean canProcessEvent(RentalOrder order, OrderEvent event) {
        try {
            getTargetStatus(OrderStatus.of(order.getStatus()), event);
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }
}
