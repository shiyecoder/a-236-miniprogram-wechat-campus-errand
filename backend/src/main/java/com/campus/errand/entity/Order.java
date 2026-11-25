package com.campus.errand.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class Order {
    private Long id;
    private String orderNo;
    private Long taskId;
    private Long userId;
    private Long accepterId;
    private BigDecimal amount;
    private Integer status;
    private String verifyCode;
    private String completePhoto;
    private BigDecimal runnerLatitude;
    private BigDecimal runnerLongitude;
    private Date locationUpdateTime;
    private Date payTime;
    private Date completeTime;
    private Date createTime;
    private Date updateTime;
    private String taskTitle;
    private String userNickname;
    private String accepterNickname;
}
