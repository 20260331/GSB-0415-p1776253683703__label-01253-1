package com.carrental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.entity.RentalOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 租赁订单Mapper接口
 */
@Mapper
public interface RentalOrderMapper extends BaseMapper<RentalOrder> {

    /**
     * 分页查询订单（关联查询用户和车辆信息）
     */
    @Select("<script>" +
            "SELECT o.*, " +
            "u.username, u.real_name AS user_real_name, " +
            "v.plate_number, CONCAT(v.brand, ' ', v.model) AS vehicle_info, " +
            "v.image_url AS vehicle_image " +
            "FROM rental_order o " +
            "LEFT JOIN sys_user u ON o.user_id = u.id " +
            "LEFT JOIN vehicle v ON o.vehicle_id = v.id " +
            "WHERE 1=1 " +
            "<if test='userId != null'>AND o.user_id = #{userId}</if> " +
            "<if test='status != null'>AND o.status = #{status}</if> " +
            "ORDER BY o.create_time DESC" +
            "</script>")
    IPage<RentalOrder> selectPageWithDetails(Page<RentalOrder> page,
                                             @Param("userId") Long userId,
                                             @Param("status") Integer status);

    /**
     * 按车辆分类统计订单数量
     */
    @Select("SELECT c.name AS categoryName, COUNT(o.id) AS orderCount " +
            "FROM vehicle_category c " +
            "LEFT JOIN vehicle v ON c.id = v.category_id " +
            "LEFT JOIN rental_order o ON v.id = o.vehicle_id " +
            "GROUP BY c.id, c.name " +
            "ORDER BY orderCount DESC")
    List<Map<String, Object>> selectCategoryOrderStats();
}
