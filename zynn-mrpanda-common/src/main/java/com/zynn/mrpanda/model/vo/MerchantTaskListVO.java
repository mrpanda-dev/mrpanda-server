package com.zynn.mrpanda.model.vo;

/**
 * @author caibq
 * @date 2025/6/23
 * @description:商家任务列表VO
 */

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MerchantTaskListVO {
    /**
     * 任务ID
     */
    private Long id;

    /**
     * 任务标题
     */
    private String taskTitle;

    /**
     * 任务类型：CONSUMPTION:支付消费 NFC:NFC打卡
     */
    private String taskType;

    /**
     * 任务条件描述
     */
    private String taskCondition;

    /**
     * 任务奖励积分
     */
    private Integer rewardPoints;

    /**
     * 参与人数上限
     */
    private Integer maxParticipants;

    /**
     * 当前参与人数
     */
    private Integer currentParticipants;

    /**
     * 完成任务人数
     */
    private Integer completedParticipants;

    /**
     * 任务结束时间
     */
    private LocalDateTime endTime;

    /**
     * 任务状态：0-审核中 -1 审核失败 1-进行中,2-已结束
     */
    private Integer status;

    /**
     * 进行中的任务
     */
    private Integer runningTaskNum;

    /**
     * 总任务数量
     */
    private Integer totalTaskNum;

    /**
     * 完成时间s
     */
    private Long taskDuration;
    /**
     * 剩余时间格式化的
     */
    private String remainingTime;

    /**
     * 发放任务奖励积分
     */
    private Long totalRewardGiven;

}
