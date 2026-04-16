package com.carrental.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.carrental.common.PageResult;
import com.carrental.common.Result;
import com.carrental.entity.Review;
import com.carrental.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/review", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /** 获取评价列表 */
    @GetMapping("/list")
    public Result<PageResult<Review>> getReviewList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long vehicleId) {
        IPage<Review> page = reviewService.getReviewList(current, size, vehicleId);
        return Result.success(PageResult.of(page));
    }

    /** 添加评价 */
    @PostMapping("/add")
    public Result<Review> addReview(@RequestBody Review review, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        review.setUserId(userId);
        Review result = reviewService.addReview(review);
        return Result.success("评价成功", result);
    }

    /** 检查订单是否已评价 */
    @GetMapping("/check/{orderId}")
    public Result<Boolean> checkReviewed(@PathVariable Long orderId) {
        boolean reviewed = reviewService.hasReviewed(orderId);
        return Result.success(reviewed);
    }

    /** 根据订单ID获取评价 */
    @GetMapping("/order/{orderId}")
    public Result<Review> getByOrderId(@PathVariable Long orderId) {
        Review review = reviewService.getByOrderId(orderId);
        return Result.success(review);
    }

    /** 获取车辆评价统计 */
    @GetMapping("/stats/{vehicleId}")
    public Result<Map<String, Object>> getVehicleStats(@PathVariable Long vehicleId) {
        Map<String, Object> stats = reviewService.getVehicleReviewStats(vehicleId);
        return Result.success(stats);
    }
}
