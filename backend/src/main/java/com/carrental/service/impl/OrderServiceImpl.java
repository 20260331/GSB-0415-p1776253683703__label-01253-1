package com.carrental.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.*;
import com.carrental.entity.Payment;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.PaymentMapper;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单服务实现类
 *
 * 【订单域职责】
 * - 订单生命周期管理（创建、查询、统计）
 * - 订单状态流转（通过状态机统一管理）
 * - 发布订单状态变更事件，触发联动逻辑
 *
 * 【支付域职责】- 参见 PaymentServiceImpl
 * - 支付流程管理（创建支付、查询支付状态、处理回调）
 * - 支付状态管理
 * - 调用订单域接口更新订单状态
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private RentalOrderMapper orderMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public IPage<RentalOrder> getOrderList(Integer current, Integer size, Long userId, Integer status) {
        Page<RentalOrder> page = new Page<>(current, size);
        IPage<RentalOrder> result = orderMapper.selectPageWithDetails(page, userId, status);
        result.getRecords().forEach(this::processVehicleImageUrl);
        return result;
    }

    private void processVehicleImageUrl(RentalOrder order) {
        if (order != null && order.getVehicleImage() != null) {
            String imageUrl = order.getVehicleImage();
            if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/api/")) {
                return;
            }
            order.setVehicleImage("/api/file/image/" + imageUrl);
        }
    }

    @Override
    public RentalOrder getOrderById(Long id) {
        if (id == null) {
            throw new BusinessException("订单ID不能为空");
        }
        RentalOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RentalOrder createOrder(RentalOrder order) {
        validateCreateOrder(order);

        Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
        validateVehicleAvailable(vehicle);

        calculateOrderAmount(order, vehicle);
        order.setOrderNo("RO" + IdUtil.getSnowflakeNextIdStr());
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
        orderMapper.insert(order);

        publishStatusChangeEvent(order, null, OrderStatus.PENDING_PAYMENT, OrderEvent.CREATE);

        log.info("创建订单成功: orderNo={}, userId={}, vehicleId={}, totalAmount={}",
                order.getOrderNo(), order.getUserId(), order.getVehicleId(), order.getTotalAmount());

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId, Integer paymentMethod) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }
        if (paymentMethod == null) {
            throw new BusinessException("支付方式不能为空");
        }

        RentalOrder order = getOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());

        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.PAY_SUCCESS);

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setPaymentNo("PAY" + IdUtil.getSnowflakeNextIdStr());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.SUCCESS.getCode());
        payment.setPaymentTime(new Date());
        paymentMapper.insert(payment);

        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.PAY_SUCCESS);

        log.info("订单支付成功，等待管理员审核: orderId={}, paymentNo={}, amount={}",
                orderId, payment.getPaymentNo(), payment.getAmount());

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        RentalOrder order = getOrderById(orderId);
        validateOrderOwner(order, userId);

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.CANCEL);

        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.CANCEL);

        log.info("取消订单: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnVehicle(Long orderId) {
        RentalOrder order = getOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.RETURN_VEHICLE);

        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.RETURN_VEHICLE);

        log.info("归还车辆: orderId={}, vehicleId={}", orderId, order.getVehicleId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveOrder(Long orderId) {
        RentalOrder order = getOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.APPROVE);

        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.APPROVE);

        log.info("审核订单通过: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentSuccess(Long orderId) {
        RentalOrder order = getOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());

        if (currentStatus != OrderStatus.PENDING_PAYMENT) {
            log.warn("订单状态不是待支付，跳过状态更新: orderId={}, status={}",
                orderId, currentStatus.getDesc());
            return true;
        }

        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.PAY_SUCCESS);
        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.PAY_SUCCESS);

        log.info("支付回调成功，订单状态更新为已支付: orderId={}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleRefund(Long orderId) {
        RentalOrder order = getOrderById(orderId);
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());

        OrderStatus targetStatus = OrderStateMachine.transition(currentStatus, OrderEvent.REFUND);
        updateOrderStatus(order, currentStatus, targetStatus, OrderEvent.REFUND);

        log.info("退款成功，订单状态更新为已取消: orderId={}", orderId);
        return true;
    }

    private void updateOrderStatus(RentalOrder order, OrderStatus oldStatus,
                                   OrderStatus newStatus, OrderEvent event) {
        order.setStatus(newStatus.getCode());
        orderMapper.updateById(order);
        publishStatusChangeEvent(order, oldStatus, newStatus, event);
    }

    private void publishStatusChangeEvent(RentalOrder order, OrderStatus oldStatus,
                                          OrderStatus newStatus, OrderEvent event) {
        OrderStatusChangeEvent statusChangeEvent = new OrderStatusChangeEvent(
            order,
            oldStatus != null ? oldStatus : OrderStatus.PENDING_PAYMENT,
            newStatus,
            event
        );
        eventPublisher.publishEvent(statusChangeEvent);
    }

    private void validateCreateOrder(RentalOrder order) {
        if (order.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (order.getVehicleId() == null) {
            throw new BusinessException("车辆ID不能为空");
        }
        if (order.getStartTime() == null || order.getEndTime() == null) {
            throw new BusinessException("租赁时间不能为空");
        }
        if (order.getStartTime().after(order.getEndTime())) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        if (order.getStartTime().before(new Date())) {
            throw new BusinessException("开始时间不能早于当前时间");
        }
    }

    private void validateVehicleAvailable(Vehicle vehicle) {
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE.getCode()) {
            throw new BusinessException("车辆当前不可租赁");
        }
    }

    private void validateOrderOwner(RentalOrder order, Long userId) {
        if (userId != null && !order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
    }

    private void calculateOrderAmount(RentalOrder order, Vehicle vehicle) {
        long days = DateUtil.between(order.getStartTime(), order.getEndTime(), DateUnit.DAY);
        if (days == 0) {
            days = 1;
        }
        order.setRentalDays((int) days);
        order.setTotalAmount(vehicle.getDailyRent().multiply(new BigDecimal(days)));
    }

    @Override
    public Map<String, Object> getOrderStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        Long totalOrders = orderMapper.selectCount(null);
        statistics.put("totalOrders", totalOrders);

        LambdaQueryWrapper<RentalOrder> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(RentalOrder::getStatus, OrderStatus.PENDING_PAYMENT.getCode());
        Long pendingOrders = orderMapper.selectCount(pendingWrapper);
        statistics.put("pendingOrders", pendingOrders);

        LambdaQueryWrapper<RentalOrder> rentingWrapper = new LambdaQueryWrapper<>();
        rentingWrapper.eq(RentalOrder::getStatus, OrderStatus.RENTING.getCode());
        Long rentingOrders = orderMapper.selectCount(rentingWrapper);
        statistics.put("rentingOrders", rentingOrders);

        LambdaQueryWrapper<RentalOrder> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(RentalOrder::getStatus, OrderStatus.RETURNED.getCode());
        Long completedOrders = orderMapper.selectCount(completedWrapper);
        statistics.put("completedOrders", completedOrders);

        LambdaQueryWrapper<RentalOrder> paidWrapper = new LambdaQueryWrapper<>();
        paidWrapper.in(RentalOrder::getStatus,
            OrderStatus.PAID.getCode(),
            OrderStatus.RENTING.getCode(),
            OrderStatus.RETURNED.getCode());
        List<RentalOrder> paidOrders = orderMapper.selectList(paidWrapper);
        BigDecimal totalRevenue = paidOrders.stream()
                .map(RentalOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalRevenue", totalRevenue);

        return statistics;
    }

    @Override
    public List<Map<String, Object>> getOrderTrend() {
        List<Map<String, Object>> trend = new java.util.ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            Date date = DateUtil.offsetDay(new Date(), -i);
            String dateStr = DateUtil.format(date, "MM-dd");
            Date startOfDay = DateUtil.beginOfDay(date);
            Date endOfDay = DateUtil.endOfDay(date);

            LambdaQueryWrapper<RentalOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.between(RentalOrder::getCreateTime, startOfDay, endOfDay);
            Long orderCount = orderMapper.selectCount(orderWrapper);

            LambdaQueryWrapper<RentalOrder> revenueWrapper = new LambdaQueryWrapper<>();
            revenueWrapper.between(RentalOrder::getCreateTime, startOfDay, endOfDay)
                         .in(RentalOrder::getStatus,
                             OrderStatus.PAID.getCode(),
                             OrderStatus.RENTING.getCode(),
                             OrderStatus.RETURNED.getCode());
            List<RentalOrder> dayOrders = orderMapper.selectList(revenueWrapper);
            BigDecimal dayRevenue = dayOrders.stream()
                    .map(RentalOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dateStr);
            dayData.put("orders", orderCount);
            dayData.put("revenue", dayRevenue);
            trend.add(dayData);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getCategoryOrderStats() {
        return orderMapper.selectCategoryOrderStats();
    }
}
