package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 用户游戏状态VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserGameStatusVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 场次ID
     */
    private Long sessionId;

    /**
     * 当前轮次
     */
    private Integer currentRound;

    /**
     * 用户锁定的区域
     */
    private Long areaId;

    /**
     * 是否锁定位置：0-未锁定，1-已锁定
     */
    private Integer isLocationLocked;

    /**
     * 用户当前经度
     */
    private Double userLongitude;

    /**
     * 用户当前纬度
     */
    private Double userLatitude;

    /**
     * 用户的状态：0-进行中，1-已淘汰，2-获胜
     */
    private Integer status;

    /**
     * 剩余时间（秒）
     */
    private Long remainingTime;
    
    /**
     * 是否在死神动画时间内：0-否，1-是
     */
    private Integer isInDeathAnimation;
    
    /**
     * 获得积分
     */
    private Integer earnedPoints;

    /**
     * 被淘汰的区域编号
     */
    private Integer eliminatedAreaNumber;

}