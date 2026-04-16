package com.carrental.controller;

import com.carrental.entity.Vehicle;
import com.carrental.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 车辆控制器集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
public class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VehicleService vehicleService;

    @Test
    void testGetVehicleById() throws Exception {
        // 准备测试数据
        Vehicle vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setPlateNumber("京A88888");
        vehicle.setBrand("大众");
        vehicle.setModel("朗逸");
        vehicle.setDailyRent(new BigDecimal("150.00"));
        
        when(vehicleService.getVehicleById(1L)).thenReturn(vehicle);

        // 执行测试
        mockMvc.perform(get("/vehicle/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.plateNumber").value("京A88888"));
    }

    @Test
    void testAddVehicle() throws Exception {
        // 准备测试数据
        String vehicleJson = "{\"plateNumber\":\"京B12345\",\"brand\":\"丰田\",\"model\":\"凯美瑞\"," +
                "\"categoryId\":2,\"dailyRent\":280,\"color\":\"黑色\",\"seats\":5,\"status\":1}";
        
        when(vehicleService.addVehicle(any())).thenReturn(true);

        // 执行测试
        mockMvc.perform(post("/vehicle/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(vehicleJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateVehicle() throws Exception {
        // 准备测试数据
        String vehicleJson = "{\"id\":1,\"plateNumber\":\"京A88888\",\"brand\":\"大众\"," +
                "\"model\":\"朗逸Plus\",\"categoryId\":1,\"dailyRent\":180,\"color\":\"白色\"," +
                "\"seats\":5,\"status\":1}";
        
        when(vehicleService.updateVehicle(any())).thenReturn(true);

        // 执行测试
        mockMvc.perform(put("/vehicle/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(vehicleJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteVehicle() throws Exception {
        when(vehicleService.deleteVehicle(1L)).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/vehicle/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetCategoryList() throws Exception {
        // 执行测试
        mockMvc.perform(get("/vehicle/category/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
