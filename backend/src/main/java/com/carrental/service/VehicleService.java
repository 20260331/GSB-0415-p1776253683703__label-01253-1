package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.Vehicle;
import com.carrental.entity.VehicleCategory;
import java.util.List;

/**
 * 车辆服务接口
 */
public interface VehicleService {

    /**
     * 分页查询车辆列表
     */
    IPage<Vehicle> getVehicleList(Integer current, Integer size, Long categoryId, Integer status, String keyword);

    /**
     * 根据ID获取车辆详情
     */
    Vehicle getVehicleById(Long id);

    /**
     * 添加车辆
     */
    boolean addVehicle(Vehicle vehicle);

    /**
     * 更新车辆信息
     */
    boolean updateVehicle(Vehicle vehicle);

    /**
     * 删除车辆
     */
    boolean deleteVehicle(Long id);

    /**
     * 更新车辆状态
     */
    boolean updateVehicleStatus(Long id, Integer status);

    /**
     * 获取车辆分类列表
     */
    List<VehicleCategory> getCategoryList();
}
