package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.AdminOnly;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.Vehicle;
import com.carrental.entity.VehicleCategory;
import com.carrental.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 车辆控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping(value = "/vehicle", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    /**
     * 分页查询车辆列表（公开接口）
     */
    @GetMapping("/list")
    public Result<PageResult<Vehicle>> getVehicleList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        IPage<Vehicle> page = vehicleService.getVehicleList(current, size, categoryId, status, keyword);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取车辆详情（需登录）
     */
    @GetMapping("/{id}")
    public Result<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return Result.success(vehicle);
    }

    /**
     * 添加车辆（仅管理员）
     */
    @AdminOnly
    @PostMapping
    public Result<Void> addVehicle(@RequestBody @Valid Vehicle vehicle) {
        vehicleService.addVehicle(vehicle);
        return Result.success("添加成功", null);
    }

    /**
     * 更新车辆信息（仅管理员）
     */
    @AdminOnly
    @PutMapping("/{id}")
    public Result<Void> updateVehicle(@PathVariable Long id, @RequestBody @Valid Vehicle vehicle) {
        vehicle.setId(id);
        vehicleService.updateVehicle(vehicle);
        return Result.success("更新成功", null);
    }

    /**
     * 删除车辆（仅管理员）
     */
    @AdminOnly
    @DeleteMapping("/{id}")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return Result.success("删除成功", null);
    }

    /**
     * 更新车辆状态（仅管理员）
     */
    @AdminOnly
    @PatchMapping("/{id}/status")
    public Result<Void> updateVehicleStatus(@PathVariable Long id, @RequestParam Integer status) {
        vehicleService.updateVehicleStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 获取车辆分类列表（公开接口）
     */
    @GetMapping("/category/list")
    public Result<List<VehicleCategory>> getCategoryList() {
        List<VehicleCategory> list = vehicleService.getCategoryList();
        return Result.success(list);
    }

    // ============ 兼容旧接口（保持向后兼容） ============

    /**
     * 添加车辆（旧接口，保持兼容）
     */
    @AdminOnly
    @PostMapping("/add")
    public Result<Void> addVehicleLegacy(@RequestBody @Valid Vehicle vehicle) {
        return addVehicle(vehicle);
    }

    /**
     * 更新车辆信息（旧接口，保持兼容）
     */
    @AdminOnly
    @PutMapping("/update")
    public Result<Void> updateVehicleLegacy(@RequestBody @Valid Vehicle vehicle) {
        vehicleService.updateVehicle(vehicle);
        return Result.success("更新成功", null);
    }

    /**
     * 删除车辆（旧接口，保持兼容）
     */
    @AdminOnly
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteVehicleLegacy(@PathVariable Long id) {
        return deleteVehicle(id);
    }

    /**
     * 更新车辆状态（旧接口，保持兼容）
     */
    @AdminOnly
    @PutMapping("/updateStatus")
    public Result<Void> updateVehicleStatusLegacy(@RequestParam Long id, @RequestParam Integer status) {
        vehicleService.updateVehicleStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
