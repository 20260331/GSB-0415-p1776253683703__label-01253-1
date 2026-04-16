package com.carrental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    @Select("<script>" +
            "SELECT r.*, u.username, CONCAT(v.brand, ' ', v.model) as vehicle_info " +
            "FROM review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "LEFT JOIN vehicle v ON r.vehicle_id = v.id " +
            "<where>" +
            "<if test='vehicleId != null'> AND r.vehicle_id = #{vehicleId}</if>" +
            "</where>" +
            "ORDER BY r.create_time DESC" +
            "</script>")
    IPage<Review> selectPageWithDetails(Page<Review> page, @Param("vehicleId") Long vehicleId);

    @Select("SELECT AVG(rating) FROM review WHERE vehicle_id = #{vehicleId}")
    Double getAverageRating(@Param("vehicleId") Long vehicleId);

    @Select("SELECT COUNT(*) FROM review WHERE vehicle_id = #{vehicleId}")
    Long getReviewCount(@Param("vehicleId") Long vehicleId);
}
