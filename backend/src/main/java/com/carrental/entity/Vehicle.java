package com.carrental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车辆实体类
 */
@Data
@TableName("vehicle")
public class Vehicle implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 车辆ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 车牌号
     */
    @NotBlank(message = "车牌号不能为空")
    private String plateNumber;

    /**
     * 品牌
     */
    @NotBlank(message = "品牌不能为空")
    private String brand;

    /**
     * 型号
     */
    @NotBlank(message = "型号不能为空")
    private String model;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称（非数据库字段）
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 日租金（元）
     */
    private BigDecimal dailyRent;

    /**
     * 颜色
     */
    private String color;

    /**
     * 座位数
     */
    private Integer seats;

    /**
     * 车辆图片URL
     */
    private String imageUrl;

    /**
     * 状态：0-维护中，1-可租赁，2-已租出
     */
    private Integer status;

    /**
     * 车辆描述
     */
    private String description;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
