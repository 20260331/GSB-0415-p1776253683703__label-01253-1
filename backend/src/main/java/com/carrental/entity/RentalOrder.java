package com.carrental.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 租赁订单实体类
 */
@Data
@TableName("rental_order")
public class RentalOrder implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 用户真实姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String userRealName;

    /**
     * 车辆ID
     */
    private Long vehicleId;

    /**
     * 车牌号（非数据库字段）
     */
    @TableField(exist = false)
    private String plateNumber;

    /**
     * 车辆品牌型号（非数据库字段）
     */
    @TableField(exist = false)
    private String vehicleInfo;

    /**
     * 车辆图片（非数据库字段）
     */
    @TableField(exist = false)
    private String vehicleImage;

    /**
     * 租赁开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 租赁结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 租赁天数
     */
    private Integer rentalDays;

    /**
     * 总金额（元）
     */
    private BigDecimal totalAmount;

    /**
     * 状态：0-待支付，1-已支付，2-租赁中，3-已归还，4-已取消
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 下单时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
