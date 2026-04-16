package com.carrental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.BusinessException;
import com.carrental.entity.Vehicle;
import com.carrental.entity.VehicleCategory;
import com.carrental.mapper.VehicleCategoryMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车辆服务实现类
 */
@Slf4j
@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private VehicleCategoryMapper categoryMapper;

    /**
     * 处理图片URL，将相对路径转换为完整的API路径
     */
    private void processImageUrl(Vehicle vehicle) {
        if (vehicle != null && vehicle.getImageUrl() != null) {
            String imageUrl = vehicle.getImageUrl();
            // 如果已经是完整URL或已经是API路径，则不处理
            if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("/api/")) {
                return;
            }
            // 添加API前缀
            vehicle.setImageUrl("/api/file/image/" + imageUrl);
        }
    }

    @Override
    public IPage<Vehicle> getVehicleList(Integer current, Integer size, Long categoryId, Integer status, String keyword) {
        Page<Vehicle> page = new Page<>(current, size);
        IPage<Vehicle> result = vehicleMapper.selectPageWithCategory(page, categoryId, status, keyword);
        // 处理图片URL
        result.getRecords().forEach(this::processImageUrl);
        return result;
    }

    @Override
    public Vehicle getVehicleById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }

        // 查询分类名称
        if (vehicle.getCategoryId() != null) {
            VehicleCategory category = categoryMapper.selectById(vehicle.getCategoryId());
            if (category != null) {
                vehicle.setCategoryName(category.getName());
            }
        }

        // 处理图片URL
        processImageUrl(vehicle);

        return vehicle;
    }

    @Override
    public boolean addVehicle(Vehicle vehicle) {
        // 校验车牌号是否已存在
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getPlateNumber, vehicle.getPlateNumber());
        Long count = vehicleMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("车牌号已存在");
        }

        // 校验分类是否存在
        if (vehicle.getCategoryId() != null) {
            VehicleCategory category = categoryMapper.selectById(vehicle.getCategoryId());
            if (category == null) {
                throw new BusinessException("车辆分类不存在");
            }
        }

        // 设置默认状态
        if (vehicle.getStatus() == null) {
            vehicle.setStatus(1); // 默认可租赁
        }

        int rows = vehicleMapper.insert(vehicle);
        log.info("添加车辆: plateNumber={}", vehicle.getPlateNumber());
        return rows > 0;
    }

    @Override
    public boolean updateVehicle(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            throw new BusinessException("车辆ID不能为空");
        }

        Vehicle existVehicle = vehicleMapper.selectById(vehicle.getId());
        if (existVehicle == null) {
            throw new BusinessException("车辆不存在");
        }

        // 如果修改了车牌号，检查新车牌号是否已存在
        if (vehicle.getPlateNumber() != null && !vehicle.getPlateNumber().equals(existVehicle.getPlateNumber())) {
            LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Vehicle::getPlateNumber, vehicle.getPlateNumber());
            wrapper.ne(Vehicle::getId, vehicle.getId());
            Long count = vehicleMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("车牌号已存在");
            }
        }

        int rows = vehicleMapper.updateById(vehicle);
        log.info("更新车辆信息: vehicleId={}", vehicle.getId());
        return rows > 0;
    }

    @Override
    public boolean deleteVehicle(Long id) {
        if (id == null) {
            throw new BusinessException("车辆ID不能为空");
        }

        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }

        // 如果车辆已租出，不允许删除
        if (vehicle.getStatus() == 2) {
            throw new BusinessException("车辆已租出，无法删除");
        }

        int rows = vehicleMapper.deleteById(id);
        log.info("删除车辆: vehicleId={}", id);
        return rows > 0;
    }

    @Override
    public boolean updateVehicleStatus(Long id, Integer status) {
        if (id == null || status == null) {
            throw new BusinessException("参数不能为空");
        }

        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }

        vehicle.setStatus(status);
        int rows = vehicleMapper.updateById(vehicle);
        log.info("更新车辆状态: vehicleId={}, status={}", id, status);
        return rows > 0;
    }

    @Override
    public List<VehicleCategory> getCategoryList() {
        LambdaQueryWrapper<VehicleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleCategory::getSortOrder);
        return categoryMapper.selectList(wrapper);
    }
}
