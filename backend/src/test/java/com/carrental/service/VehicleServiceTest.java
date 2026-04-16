package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.Vehicle;
import com.carrental.entity.VehicleCategory;
import com.carrental.mapper.VehicleCategoryMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.impl.VehicleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 车辆服务测试类
 */
@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private VehicleCategoryMapper categoryMapper;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private Vehicle testVehicle;
    private VehicleCategory testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new VehicleCategory();
        testCategory.setId(1L);
        testCategory.setName("经济型");
        testCategory.setSortOrder(1);

        testVehicle = new Vehicle();
        testVehicle.setId(1L);
        testVehicle.setPlateNumber("京A88888");
        testVehicle.setBrand("大众");
        testVehicle.setModel("朗逸");
        testVehicle.setCategoryId(1L);
        testVehicle.setDailyRent(new BigDecimal("150.00"));
        testVehicle.setColor("白色");
        testVehicle.setSeats(5);
        testVehicle.setStatus(1);
        testVehicle.setDescription("经济实惠");
    }

    @Test
    void testGetVehicleById_Success() {
        // 准备测试数据
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);
        when(categoryMapper.selectById(1L)).thenReturn(testCategory);

        // 执行测试
        Vehicle result = vehicleService.getVehicleById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals("京A88888", result.getPlateNumber());
        assertEquals("经济型", result.getCategoryName());
        
        // 验证方法调用
        verify(vehicleMapper, times(1)).selectById(1L);
        verify(categoryMapper, times(1)).selectById(1L);
    }

    @Test
    void testAddVehicle_Success() {
        // 准备测试数据
        when(vehicleMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.selectById(1L)).thenReturn(testCategory);
        when(vehicleMapper.insert(any())).thenReturn(1);

        // 执行测试
        boolean result = vehicleService.addVehicle(testVehicle);

        // 验证结果
        assertTrue(result);
        verify(vehicleMapper, times(1)).insert(any());
    }

    @Test
    void testAddVehicle_DuplicatePlateNumber() {
        // 准备测试数据
        when(vehicleMapper.selectCount(any())).thenReturn(1L);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            vehicleService.addVehicle(testVehicle);
        });
        
        verify(vehicleMapper, never()).insert(any());
    }

    @Test
    void testUpdateVehicle_Success() {
        // 准备测试数据
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);
        when(vehicleMapper.selectCount(any())).thenReturn(0L);
        when(vehicleMapper.updateById(any())).thenReturn(1);

        // 执行测试
        boolean result = vehicleService.updateVehicle(testVehicle);

        // 验证结果
        assertTrue(result);
        verify(vehicleMapper, times(1)).updateById(any());
    }

    @Test
    void testDeleteVehicle_Success() {
        // 准备测试数据
        testVehicle.setStatus(1); // 可租赁状态
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);
        when(vehicleMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        boolean result = vehicleService.deleteVehicle(1L);

        // 验证结果
        assertTrue(result);
        verify(vehicleMapper, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteVehicle_RentedVehicle() {
        // 准备测试数据
        testVehicle.setStatus(2); // 已租出状态
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);

        // 执行测试并验证异常
        assertThrows(Exception.class, () -> {
            vehicleService.deleteVehicle(1L);
        });
        
        verify(vehicleMapper, never()).deleteById(any());
    }

    @Test
    void testGetCategoryList() {
        // 准备测试数据
        List<VehicleCategory> categories = Arrays.asList(testCategory);
        when(categoryMapper.selectList(any())).thenReturn(categories);

        // 执行测试
        List<VehicleCategory> result = vehicleService.getCategoryList();

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("经济型", result.get(0).getName());
    }

    @Test
    void testUpdateVehicleStatus_Success() {
        // 准备测试数据
        when(vehicleMapper.selectById(1L)).thenReturn(testVehicle);
        when(vehicleMapper.updateById(any())).thenReturn(1);

        // 执行测试
        boolean result = vehicleService.updateVehicleStatus(1L, 2);

        // 验证结果
        assertTrue(result);
        verify(vehicleMapper, times(1)).updateById(any());
    }
}
