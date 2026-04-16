package com.carrental.service;

import com.carrental.common.OrderStatusMachine;
import com.carrental.entity.Payment;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Vehicle;
import com.carrental.mapper.PaymentMapper;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 订单服务测试类
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class OrderServiceTest {

    @Mock
    private RentalOrderMapper orderMapper;

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private OrderStatusMachine orderStatusMachine;

    @InjectMocks
    private OrderServiceImpl orderService;

    private RentalOrder testOrder;
    private Vehicle testVehicle;

    @BeforeEach
    void setUp() {
        testVehicle = new Vehicle();
        testVehicle.setId(1L);
        testVehicle.setPlateNumber("京A88888");
        testVehicle.setBrand("大众");
        testVehicle.setModel("朗逸");
        testVehicle.setDailyRent(new BigDecimal("150.00"));
        testVehicle.setStatus(1); // 可租赁

        testOrder = new RentalOrder();
        testOrder.setId(1L);
        testOrder.setOrderNo("RO20260131000001");
        testOrder.setUserId(1L);
        testOrder.setVehicleId(1L);
        testOrder.setStartTime(new Date(System.currentTimeMillis() + 86400000)); // 明天
        testOrder.setEndTime(new Date(System.currentTimeMillis() + 259200000)); // 后天
        testOrder.setRentalDays(2);
        testOrder.setTotalAmount(new BigDecimal("300.00"));
        testOrder.setStatus(0); // 待支付
    }

    @Test
    void testCreateOrder_Success() {
        // 准备测试数据
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);
        when(orderMapper.insert(any())).thenReturn(1);
        when(vehicleMapper.updateById(any())).thenReturn(1);

        // 执行测试
        RentalOrder result = orderService.createOrder(testOrder);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getOrderNo());
        assertEquals(0, result.getStatus());

        // 验证方法调用
        verify(vehicleMapper, times(1)).selectById(1L);
        verify(orderMapper, times(1)).insert(any());
        verify(vehicleMapper, times(1)).updateById(any());
    }

    @Test
    void testCreateOrder_VehicleNotAvailable() {
        // 准备测试数据
        testVehicle.setStatus(2); // 已租出
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            orderService.createOrder(testOrder);
        });

        verify(orderMapper, never()).insert(any());
    }

    @Test
    void testCreateOrder_InvalidTimeRange() {
        // 准备测试数据
        testOrder.setStartTime(new Date(System.currentTimeMillis() - 86400000)); // 昨天
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            orderService.createOrder(testOrder);
        });

        verify(orderMapper, never()).insert(any());
    }

    @Test
    void testPayOrder_Success() {
        // 准备测试数据
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(paymentMapper.insert(any())).thenReturn(1);
        when(orderStatusMachine.processEvent(1L, OrderStatusMachine.OrderEvent.PAY_SUCCESS)).thenReturn(true);

        // 执行测试
        boolean result = orderService.payOrder(1L, 1);

        // 验证结果
        assertTrue(result);
        verify(paymentMapper, times(1)).insert(any());
        verify(orderStatusMachine, times(1)).processEvent(1L, OrderStatusMachine.OrderEvent.PAY_SUCCESS);
    }

    @Test
    void testPayOrder_WrongStatus() {
        // 准备测试数据
        testOrder.setStatus(1); // 已支付
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            orderService.payOrder(1L, 1);
        });

        verify(paymentMapper, never()).insert(any());
    }

    @Test
    void testCancelOrder_Success() {
        // 准备测试数据
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderStatusMachine.processEvent(1L, OrderStatusMachine.OrderEvent.CANCEL)).thenReturn(true);

        // 执行测试
        boolean result = orderService.cancelOrder(1L, 1L);

        // 验证结果
        assertTrue(result);
        verify(orderStatusMachine, times(1)).processEvent(1L, OrderStatusMachine.OrderEvent.CANCEL);
    }

    @Test
    void testReturnVehicle_Success() {
        // 准备测试数据
        testOrder.setStatus(2); // 租赁中
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderStatusMachine.processEvent(1L, OrderStatusMachine.OrderEvent.RETURN_VEHICLE)).thenReturn(true);

        // 执行测试
        boolean result = orderService.returnVehicle(1L);

        // 验证结果
        assertTrue(result);
        verify(orderStatusMachine, times(1)).processEvent(1L, OrderStatusMachine.OrderEvent.RETURN_VEHICLE);
    }

    @Test
    void testReturnVehicle_WrongStatus() {
        // 准备测试数据
        testOrder.setStatus(0); // 待支付
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            orderService.returnVehicle(1L);
        });

        verify(vehicleMapper, never()).updateById(any());
    }
}
