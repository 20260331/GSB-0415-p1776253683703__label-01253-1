package com.carrental.common;

import lombok.Getter;

/**
 * 车辆状态枚举
 */
@Getter
public enum VehicleStatus {
    
    MAINTENANCE(0, "维护中"),
    AVAILABLE(1, "可租赁"),
    RENTED(2, "已租出");

    private final int code;
    private final String desc;

    VehicleStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static VehicleStatus fromCode(int code) {
        for (VehicleStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new BusinessException("无效的车辆状态: " + code);
    }
}
