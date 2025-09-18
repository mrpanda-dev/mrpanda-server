package com.zynn.mrpanda.model.dto;

import lombok.Data;

/**
 * 用户游戏状态DTO
 */
@Data
public class UserGameStatusDTO {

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
     * 选择的区域ID
     */
    private Long areaId;

    /**
     * 用户状态：0-进行中，1-已淘汰，2-获胜
     */
    private Integer status;
    
    /**
     * 被淘汰的区域编号
     */
    private Integer eliminatedAreaNumber;
}