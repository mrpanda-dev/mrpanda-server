package com.zynn.mrpanda.service.config;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class GameConfig {
    /**
     * 游戏场次id
     */
    private Long sessionId;

    /**
     * 游戏开始时间
     */
    private Date sessionStartTime;
    /**
     * 游戏总轮数
     */
    private Integer totalRounds = 5;
    /**
     * 每轮游戏时长（分钟）
     */
    private Integer roundDurationMinutes = 10;
    /**
     * 可用的区域ID池
     */
    private List<Long> availableAreaIds; // 可用的区域ID池
    /**
     * 游戏开始时的区域数量
     */
    private Integer initialAreaCount = 6; // 第一轮区域数量
}