package com.carrental.listener;

import com.carrental.common.OrderEvent;
import com.carrental.common.OrderStatus;
import com.carrental.common.OrderStatusChangeEvent;
import com.carrental.common.VehicleStatus;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.VehicleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单状态变更监听器
 * 处理订单状态变更后的联动逻辑：
 * 1. 车辆状态同步
 * 2. 其他业务联动
 */
@Slf4j
@Component
public class OrderStatusChangeListener {

    @Autowired
    private VehicleMapper vehicleMapper;

    /**
     * 处理订单状态变更事件
     * 同步更新车辆状态
     */
    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void handleOrderStatusChange(OrderStatusChangeEvent event) {
        RentalOrder order = event.getOrder();
        OrderStatus newStatus = event.getNewStatus();
        OrderEvent triggerEvent = event.getEvent();

        log.info("收到订单状态变更事件: 订单ID={}, 旧状态={}, 新状态={}, 触发事件={}",
            order.getId(), 
            event.getOldStatus() != null ? event.getOldStatus().getDesc() : "无",
            newStatus.getDesc(), 
            triggerEvent != null ? triggerEvent.name() : "创建订单");

        switch (newStatus) {
            case PENDING_PAYMENT:
                handlePendingPayment(order);
                break;
            case CANCELLED:
                handleCancelled(order, triggerEvent);
                break;
            case RENTING:
                handleRenting(order);
                break;
            case RETURNED:
                handleReturned(order);
                break;
            default:
                log.debug("状态变更无需处理车辆状态: {}", newStatus.getDesc());
        }
    }

    /**
     * 处理待支付状态
     * 创建订单时车辆已租出
     */
    private void handlePendingPayment(RentalOrder order) {
        updateVehicleStatus(order.getVehicleId(), VehicleStatus.RENTED);
    }

    /**
     * 处理订单取消/退款
     * 恢复车辆为可租赁状态
     */
    private void handleCancelled(RentalOrder order, OrderEvent triggerEvent) {
        if (triggerEvent == OrderEvent.CANCEL || triggerEvent == OrderEvent.REFUND) {
            updateVehicleStatus(order.getVehicleId(), VehicleStatus.AVAILABLE);
        }
    }

    /**
     * 处理租赁中状态
     * 车辆保持已租出状态（创建订单时已设置，这里只是确认
     */
    private void handleRenting(RentalOrder order) {
        log.debug("订单进入租赁中状态: orderId={}", order.getId());
    }

    /**
     * 处理订单完成
     * 恢复车辆为可租赁状态
     */
    private void handleReturned(RentalOrder order) {
        updateVehicleStatus(order.getVehicleId(), VehicleStatus.AVAILABLE);
    }

    /**
     * 更新车辆状态
     */
    private void updateVehicleStatus(Long vehicleId, VehicleStatus status) {
        if (vehicleId == null) {
            log.warn("车辆ID为空，无法更新车辆状态");
            return;
        }

        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            log.warn("车辆不存在: vehicleId={}", vehicleId);
            return;
        }

        vehicle.setStatus(status.getCode());
        vehicleMapper.updateById(vehicle);

        log.info("车辆状态已更新: vehicleId={}, 状态={}", vehicleId, status.getDesc());
    }
}
