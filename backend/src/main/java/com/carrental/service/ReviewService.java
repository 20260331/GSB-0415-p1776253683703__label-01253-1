package com.carrental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.entity.Review;
import java.util.Map;

public interface ReviewService {
    
    /** 分页查询评价 */
    IPage<Review> getReviewList(Integer current, Integer size, Long vehicleId);
    
    /** 添加评价 */
    Review addReview(Review review);
    
    /** 检查订单是否已评价 */
    boolean hasReviewed(Long orderId);
    
    /** 根据订单ID获取评价 */
    Review getByOrderId(Long orderId);
    
    /** 获取车辆评价统计 */
    Map<String, Object> getVehicleReviewStats(Long vehicleId);
}
