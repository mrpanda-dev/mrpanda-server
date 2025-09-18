package com.zynn.mrpanda.model.vo.activity;

import lombok.Data;

import java.util.Date;

/**
 * 活动场次VO
 */
@Data
public class ActivitySessionVO {

    /**
     * 场次ID
     */
    private Long id;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 场次名称
     */
    private String name;

    /**
     * 场次日期
     */
    private Date sessionDate;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 场次状态：0-未开始，1-进行中，2-已结束
     */
    private Integer status;

    /**
     * 当前轮次
     */
    private Integer currentRound;

    /**
     * 总轮次
     */
    private Integer totalRounds;
    
    /**
     * 按钮状态：0-已结束，1-进入游戏，2-进行中，3-即将开始
     */
    private Integer buttonStatus;

    /**
     * 格式化后的游戏时间 (如 "AM10:00-11:00")
     */
    private String formattedGameTime;
} 