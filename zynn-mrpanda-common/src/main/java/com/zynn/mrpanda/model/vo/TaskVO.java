package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务视图对象
 */
@Data
public class TaskVO {
    private Long id;
    private String taskTitle;
    private String taskType;
    private String taskTypeDesc;
    private String taskCondition;
    private Integer rewardPoints;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Integer completedParticipants;
    private Integer totalRewardGiven;
    private Integer taskDuration;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String taskImages;
    private Integer status;
    private String statusDesc;
    private LocalDateTime createTime;

    // 计算字段
    private Long remainingTime; // 剩余时间(秒)
    private Integer remainingParticipants; // 剩余参与名额

}
