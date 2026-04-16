package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.VehicleCategory;
import java.util.List;

/**
 * 车辆分类服务接口
 */
public interface VehicleCategoryService {

    /**
     * 获取所有分类列表
     */
    List<VehicleCategory> getAllCategories();

    /**
     * 分页查询分类列表
     */
    IPage<VehicleCategory> getCategoryList(Integer current, Integer size);

    /**
     * 根据ID获取分类
     */
    VehicleCategory getCategoryById(Long id);

    /**
     * 添加分类
     */
    boolean addCategory(VehicleCategory category);

    /**
     * 更新分类
     */
    boolean updateCategory(VehicleCategory category);

    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);
}
