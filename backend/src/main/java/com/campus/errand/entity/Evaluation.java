package com.campus.errand.entity;

import lombok.Data;

import java.util.Date;

/**
 * 评价实体类
 */
@Data
public class Evaluation {
    private Long id;
    private Long orderId;
    private Long taskId;
    private Long userId;
    private Long accepterId;
    private Integer score;
    private String content;
    private Date createTime;
    /** 用户昵称 */
    private String userNickname;
    /** 跑腿员昵称 */
    private String accepterNickname;
    /** 任务标题 */
    private String taskTitle;
}
