package com.carrental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.BusinessException;
import com.carrental.entity.Vehicle;
import com.carrental.entity.VehicleCategory;
import com.carrental.mapper.VehicleCategoryMapper;
import com.carrental.mapper.VehicleMapper;
import com.carrental.service.VehicleCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车辆分类服务实现类
 */
@Slf4j
@Service
public class VehicleCategoryServiceImpl implements VehicleCategoryService {

    @Autowired
    private VehicleCategoryMapper categoryMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public List<VehicleCategory> getAllCategories() {
        LambdaQueryWrapper<VehicleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleCategory::getSortOrder);
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public IPage<VehicleCategory> getCategoryList(Integer current, Integer size) {
        Page<VehicleCategory> page = new Page<>(current, size);
        LambdaQueryWrapper<VehicleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleCategory::getSortOrder);
        return categoryMapper.selectPage(page, wrapper);
    }

    @Override
    public VehicleCategory getCategoryById(Long id) {
        if (id == null) {
            throw new BusinessException("分类ID不能为空");
        }
        VehicleCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    @Override
    public boolean addCategory(VehicleCategory category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }

        // 检查名称是否重复
        LambdaQueryWrapper<VehicleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VehicleCategory::getName, category.getName().trim());
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("分类名称已存在");
        }

        category.setName(category.getName().trim());
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }

        int rows = categoryMapper.insert(category);
        log.info("添加车辆分类: name={}", category.getName());
        return rows > 0;
    }

    @Override
    public boolean updateCategory(VehicleCategory category) {
        if (category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }

        VehicleCategory existCategory = categoryMapper.selectById(category.getId());
        if (existCategory == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查名称是否重复（排除自身）
        if (category.getName() != null && !category.getName().trim().isEmpty()) {
            LambdaQueryWrapper<VehicleCategory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(VehicleCategory::getName, category.getName().trim())
                   .ne(VehicleCategory::getId, category.getId());
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("分类名称已存在");
            }
            category.setName(category.getName().trim());
        }

        int rows = categoryMapper.updateById(category);
        log.info("更新车辆分类: id={}, name={}", category.getId(), category.getName());
        return rows > 0;
    }

    @Override
    public boolean deleteCategory(Long id) {
        if (id == null) {
            throw new BusinessException("分类ID不能为空");
        }

        VehicleCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查是否有车辆使用该分类
        LambdaQueryWrapper<Vehicle> vehicleWrapper = new LambdaQueryWrapper<>();
        vehicleWrapper.eq(Vehicle::getCategoryId, id);
        Long vehicleCount = vehicleMapper.selectCount(vehicleWrapper);
        if (vehicleCount > 0) {
            throw new BusinessException("该分类下还有" + vehicleCount + "辆车辆，无法删除");
        }

        int rows = categoryMapper.deleteById(id);
        log.info("删除车辆分类: id={}", id);
        return rows > 0;
    }
}
