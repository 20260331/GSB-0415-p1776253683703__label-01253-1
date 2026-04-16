package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.VehicleCategory;
import com.carrental.service.VehicleCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆分类控制器
 */
@Slf4j
@RestController
@RequestMapping(value = "/category", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class VehicleCategoryController {

    @Autowired
    private VehicleCategoryService categoryService;

    /**
     * 获取所有分类列表（下拉选择用）
     */
    @GetMapping("/all")
    public Result<List<VehicleCategory>> getAllCategories() {
        List<VehicleCategory> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 分页查询分类列表
     */
    @GetMapping("/list")
    public Result<PageResult<VehicleCategory>> getCategoryList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<VehicleCategory> page = categoryService.getCategoryList(current, size);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取分类详情
     */
    @GetMapping("/{id}")
    public Result<VehicleCategory> getCategoryById(@PathVariable Long id) {
        VehicleCategory category = categoryService.getCategoryById(id);
        return Result.success(category);
    }

    /**
     * 添加分类
     */
    @PostMapping("/add")
    public Result<Void> addCategory(@RequestBody VehicleCategory category) {
        categoryService.addCategory(category);
        return Result.success("添加成功", null);
    }

    /**
     * 更新分类
     */
    @PutMapping("/update")
    public Result<Void> updateCategory(@RequestBody VehicleCategory category) {
        categoryService.updateCategory(category);
        return Result.success("更新成功", null);
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }
}
