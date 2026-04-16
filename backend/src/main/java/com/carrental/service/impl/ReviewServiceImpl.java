package com.carrental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carrental.common.BusinessException;
import com.carrental.entity.RentalOrder;
import com.carrental.entity.Review;
import com.carrental.mapper.RentalOrderMapper;
import com.carrental.mapper.ReviewMapper;
import com.carrental.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private RentalOrderMapper orderMapper;

    @Override
    public IPage<Review> getReviewList(Integer current, Integer size, Long vehicleId) {
        Page<Review> page = new Page<>(current, size);
        return reviewMapper.selectPageWithDetails(page, vehicleId);
    }

    @Override
    public Review addReview(Review review) {
        if (review.getOrderId() == null) {
            throw new BusinessException("订单ID不能为空");
        }
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        // 检查订单是否存在且已完成
        RentalOrder order = orderMapper.selectById(review.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new BusinessException("只有已完成的订单才能评价");
        }

        // 检查是否已评价
        if (hasReviewed(review.getOrderId())) {
            throw new BusinessException("该订单已评价");
        }

        review.setUserId(order.getUserId());
        review.setVehicleId(order.getVehicleId());
        reviewMapper.insert(review);

        log.info("添加评价: orderId={}, rating={}", review.getOrderId(), review.getRating());
        return review;
    }

    @Override
    public boolean hasReviewed(Long orderId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        return reviewMapper.selectCount(wrapper) > 0;
    }

    @Override
    public Review getByOrderId(Long orderId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        return reviewMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, Object> getVehicleReviewStats(Long vehicleId) {
        Map<String, Object> stats = new HashMap<>();
        Double avgRating = reviewMapper.getAverageRating(vehicleId);
        Long count = reviewMapper.getReviewCount(vehicleId);
        stats.put("averageRating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 0);
        stats.put("reviewCount", count);
        return stats;
    }
}
