package com.carrental.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.BusinessException;
import com.carrental.common.OrderStateMachine;
import com.carrental.common.OrderStateMachine.OrderEvent;
import com.carrental.common.OrderStateMachine.StateTransitionContext;
import com.carrental.common.OrderStateMachine.StateTransitionResult;
import com.carrental.entity.Payment;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.PaymentMapper;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单服务实现类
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

    @Override
    public IPage<RentalOrder> getOrderList(Integer current, Integer size, Long userId, Integer status) {
        Page<RentalOrder> page = new Page<>(current, size);
        IPage<RentalOrder> result = orderMapper.selectPageWithDetails(page, userId, status);
        // 处理车辆图片URL
        result.getRecords().forEach(this::processVehicleImageUrl);
        return result;
    }

    /**
     * 处理车辆图片URL，将相对路径转换为完整的API路径
     */
    private void processVehicleImageUrl(RentalOrder order) {
        if (order != null && order.getVehicleImage() != null) {
            String imageUrl = order.getVehicleImage();
            // 如果已经是完整URL或已经是API路径，则不处理
            if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/api/")) {
                return;
            }
            // 添加API前缀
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
        // 参数校验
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

        // 查询车辆信息
        Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        if (vehicle.getStatus() != 1) {
            throw new BusinessException("车辆当前不可租赁");
        }

        // 计算租赁天数和总金额
        long days = DateUtil.between(order.getStartTime(), order.getEndTime(), DateUnit.DAY);
        if (days == 0) {
            days = 1; // 不足一天按一天计算
        }
        order.setRentalDays((int) days);
        order.setTotalAmount(vehicle.getDailyRent().multiply(new BigDecimal(days)));

        // 生成订单号
        order.setOrderNo("RO" + IdUtil.getSnowflakeNextIdStr());
        order.setStatus(0); // 待支付

        // 保存订单
        orderMapper.insert(order);

        // 更新车辆状态为已租出
        vehicle.setStatus(2);
        vehicleMapper.updateById(vehicle);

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

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 使用状态机执行支付成功事件
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.PAY_SUCCESS, "SYSTEM");
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才创建支付记录并更新订单
        if (result.getOldStatus() != result.getNewStatus()) {
            // 创建支付记录
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentNo("PAY" + IdUtil.getSnowflakeNextIdStr());
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setStatus(1); // 已支付
            payment.setPaymentTime(new Date());
            paymentMapper.insert(payment);

            // 更新订单状态
            orderMapper.updateById(order);

            log.info("订单支付成功，等待管理员审核: orderId={}, paymentNo={}, amount={}",
                    orderId, payment.getPaymentNo(), payment.getAmount());
        } else {
            log.info("订单已支付，无需重复处理: orderId={}", orderId);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 验证订单所属用户
        if (userId != null && !order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }

        // 使用状态机执行取消订单事件
        String operator = userId != null ? userId.toString() : "ADMIN";
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.CANCEL, operator);
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才更新订单和车辆状态
        if (result.getOldStatus() != result.getNewStatus()) {
            // 更新订单状态
            orderMapper.updateById(order);

            // 恢复车辆状态
            Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus(1); // 可租赁
                vehicleMapper.updateById(vehicle);
            }

            log.info("取消订单: orderId={}", orderId);
        } else {
            log.info("订单已取消，无需重复处理: orderId={}", orderId);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnVehicle(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 使用状态机执行归还车辆事件
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.RETURN_VEHICLE, "ADMIN");
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才更新订单和车辆状态
        if (result.getOldStatus() != result.getNewStatus()) {
            // 更新订单状态
            orderMapper.updateById(order);

            // 恢复车辆状态
            Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus(1); // 可租赁
                vehicleMapper.updateById(vehicle);
            }

            log.info("归还车辆: orderId={}, vehicleId={}", orderId, order.getVehicleId());
        } else {
            log.info("订单已归还，无需重复处理: orderId={}", orderId);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveOrder(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 使用状态机执行审核通过事件
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.APPROVE, "ADMIN");
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才更新订单
        if (result.getOldStatus() != result.getNewStatus()) {
            // 更新订单状态
            orderMapper.updateById(order);

            log.info("审核订单通过: orderId={}", orderId);
        } else {
            log.info("订单已审核，无需重复处理: orderId={}", orderId);
        }

        return true;
    }

    @Override
    public Map<String, Object> getOrderStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 总订单数
        Long totalOrders = orderMapper.selectCount(null);
        statistics.put("totalOrders", totalOrders);

        // 待支付订单数
        LambdaQueryWrapper<RentalOrder> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(RentalOrder::getStatus, 0);
        Long pendingOrders = orderMapper.selectCount(pendingWrapper);
        statistics.put("pendingOrders", pendingOrders);

        // 租赁中订单数
        LambdaQueryWrapper<RentalOrder> rentingWrapper = new LambdaQueryWrapper<>();
        rentingWrapper.eq(RentalOrder::getStatus, 2);
        Long rentingOrders = orderMapper.selectCount(rentingWrapper);
        statistics.put("rentingOrders", rentingOrders);

        // 已完成订单数
        LambdaQueryWrapper<RentalOrder> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(RentalOrder::getStatus, 3);
        Long completedOrders = orderMapper.selectCount(completedWrapper);
        statistics.put("completedOrders", completedOrders);

        // 总收入（已支付订单）
        LambdaQueryWrapper<RentalOrder> paidWrapper = new LambdaQueryWrapper<>();
        paidWrapper.in(RentalOrder::getStatus, 1, 2, 3);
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

        // 获取最近7天的数据
        for (int i = 6; i >= 0; i--) {
            Date date = DateUtil.offsetDay(new Date(), -i);
            String dateStr = DateUtil.format(date, "MM-dd");
            Date startOfDay = DateUtil.beginOfDay(date);
            Date endOfDay = DateUtil.endOfDay(date);

            // 查询当天订单数
            LambdaQueryWrapper<RentalOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.between(RentalOrder::getCreateTime, startOfDay, endOfDay);
            Long orderCount = orderMapper.selectCount(orderWrapper);

            // 查询当天收入（已支付订单）
            LambdaQueryWrapper<RentalOrder> revenueWrapper = new LambdaQueryWrapper<>();
            revenueWrapper.between(RentalOrder::getCreateTime, startOfDay, endOfDay)
                         .in(RentalOrder::getStatus, 1, 2, 3);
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentSuccess(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 使用状态机执行支付成功事件
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.PAY_SUCCESS, "PAYMENT_SYSTEM");
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才更新订单
        if (result.getOldStatus() != result.getNewStatus()) {
            // 更新订单状态
            orderMapper.updateById(order);

            log.info("支付成功，订单状态更新: orderId={}, {} -> {}",
                    orderId, result.getOldStatus().getDesc(), result.getNewStatus().getDesc());
        } else {
            log.info("订单已支付，无需重复处理: orderId={}", orderId);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleRefund(Long orderId) {
        if (orderId == null) {
            throw new BusinessException("订单ID不能为空");
        }

        // 查询订单
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 使用状态机执行退款事件
        StateTransitionContext context = new StateTransitionContext(order, OrderEvent.REFUND, "PAYMENT_SYSTEM");
        StateTransitionResult result = OrderStateMachine.transition(context);

        if (!result.isSuccess()) {
            throw new BusinessException(result.getMessage());
        }

        // 只有状态真正发生变化时才更新订单和车辆状态
        if (result.getOldStatus() != result.getNewStatus()) {
            // 更新订单状态
            orderMapper.updateById(order);

            // 恢复车辆状态
            Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
            if (vehicle != null) {
                vehicle.setStatus(1); // 可租赁
                vehicleMapper.updateById(vehicle);
            }

            log.info("退款成功，订单状态更新: orderId={}, {} -> {}",
                    orderId, result.getOldStatus().getDesc(), result.getNewStatus().getDesc());
        } else {
            log.info("订单已取消，无需重复处理: orderId={}", orderId);
        }

        return true;
    }
}
