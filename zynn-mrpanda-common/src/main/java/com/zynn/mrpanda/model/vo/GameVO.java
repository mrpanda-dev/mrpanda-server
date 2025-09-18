package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author caibq
 * @date 2025/7/28
 * @description:
 */
@Data
public class GameVO {
    /**
     * 是否完成游戏
     */
    private Boolean isFinished = false;

    /**
     * 场次日期
     */
    private Date sessionDate;

    /**
     * 场次开始时间
     */
    private Date startTime;

    /**
     * 场次结束时间
     */
    private Date endTime;

    /**
     * 场次序号
     */
    private Integer sessionSort;

    /**
     * 是否获得过奖励
     */
    private Boolean isReward = false;

    /**
     *timeRange
     */
    private String timeRange;

    /**
     * 场次时间format
     */
    private String sessionTimeFormat;

}
