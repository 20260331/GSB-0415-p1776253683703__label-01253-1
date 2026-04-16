package com.carrental.common;

import com.carrental.entity.RentalOrder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 订单状态变更事件
 * 用于在订单状态发生变化时发布此事件，触发后续联动逻辑
 */
@Getter
public class OrderStatusChangeEvent extends ApplicationEvent {

    private final RentalOrder order;
    private final OrderStatus oldStatus;
    private final OrderStatus newStatus;
    private final OrderEvent event;

    public OrderStatusChangeEvent(RentalOrder order, OrderStatus oldStatus, 
                                 OrderStatus newStatus, OrderEvent event) {
        super(order);
        this.order = order;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.event = event;
    }
}
