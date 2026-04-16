package com.carrental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 车辆Mapper接口
 */
@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {

    /**
     * 分页查询车辆（关联查询分类名称）
     */
    @Select("<script>" +
            "SELECT v.*, c.name AS category_name " +
            "FROM vehicle v " +
            "LEFT JOIN vehicle_category c ON v.category_id = c.id " +
            "WHERE 1=1 " +
            "<if test='categoryId != null'>AND v.category_id = #{categoryId}</if> " +
            "<if test='status != null'>AND v.status = #{status}</if> " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (v.plate_number LIKE CONCAT('%', #{keyword}, '%') " +
            "OR v.brand LIKE CONCAT('%', #{keyword}, '%') " +
            "OR v.model LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if> " +
            "ORDER BY v.create_time DESC" +
            "</script>")
    IPage<Vehicle> selectPageWithCategory(Page<Vehicle> page,
                                          @Param("categoryId") Long categoryId,
                                          @Param("status") Integer status,
                                          @Param("keyword") String keyword);
}
