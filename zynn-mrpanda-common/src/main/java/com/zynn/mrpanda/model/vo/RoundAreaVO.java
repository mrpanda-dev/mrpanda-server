package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoundAreaVO {
    /**
     * 猎杀ID
     */
    private Long killAreaId;

    /**
     * 游戏轮次
     */
    private Integer gameRound;

    /**
     * 场次ID
     */
    private Long sessionId;
    /**
     * 开始时间
     */
    private Date roundStartTime;
    /**
     * 结束时间
     */
    private Date roundEndTime;

    /**
     * 猎杀区域编号
     */
    private Integer eliminatedAreaNumber;

    /**
     * 楼层号
     */
    private Integer floorNum;


}
