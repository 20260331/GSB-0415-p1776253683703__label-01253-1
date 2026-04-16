package com.carrental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.carrental.entity.VehicleCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 车辆分类Mapper接口
 */
@Mapper
public interface VehicleCategoryMapper extends BaseMapper<VehicleCategory> {
}
