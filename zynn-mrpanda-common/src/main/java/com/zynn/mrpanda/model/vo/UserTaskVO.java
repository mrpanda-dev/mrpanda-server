package com.zynn.mrpanda.model.vo;

import java.time.LocalDateTime;

/**
 * 用户任务试图
 */
public class UserTaskVO {

    private Long id;
    private Long taskId;
    private String taskTitle;
    private String taskType;
    private String taskTypeDesc;
    private String taskCondition;
    private Integer rewardPoints;
    private Integer status;
    private String statusDesc;
    private LocalDateTime participateTime;
    private LocalDateTime completeTime;
    private LocalDateTime rewardTime;
    private LocalDateTime endTime;
    private Long remainingTime; // 剩余时间(秒)
    private String merchantName; // 商家名称
}
