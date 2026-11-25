package com.campus.errand.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 跑腿任务实体类
 */
@Data
public class Task {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String taskType;
    private BigDecimal reward;
    private String pickupAddress;
    private BigDecimal pickupLatitude;
    private BigDecimal pickupLongitude;
    private String deliveryAddress;
    private BigDecimal deliveryLatitude;
    private BigDecimal deliveryLongitude;
    private Integer status;
    private Long accepterId;
    private Date createTime;
    private Date updateTime;
    private Date acceptTime;
    private Date completeTime;
    /** 发布用户昵称 */
    private String userNickname;
    /** 接单跑腿员昵称 */
    private String accepterNickname;
}
