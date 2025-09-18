package com.zynn.mrpanda.model.dto.activity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Date;

/**
 * 活动场次DTO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivitySessionDTO {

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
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
     * 格式化后的游戏时间
     */
    private String formattedGameTime;

    /**
     *  用户奖励的按钮是否展示
     */
    private Boolean isShowUserRewardButton;
} 