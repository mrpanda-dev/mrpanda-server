package com.zynn.mrpanda.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class GameDTO {

    /**
     * 区域ID
     */
    private Long id;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 区域经度
     */
    private Double longitude;

    /**
     * 区域纬度
     */
    private Double latitude;
    /**
     * 是否被淘汰：0-否，1-是
     */
    private Integer isEliminated;

    /**
     * 区域半径
     */
    private Double radius;

    /**
     * 淘汰时间
     */
    private Date eliminationTime;

    /**
     * 游戏轮次
     */
    private Integer gameRound;

    /**
     * 本轮淘汰的区域编号
     */
    private Integer eliminatedAreaNumber;

    /**
     * 剩余区域编号（逗号分隔）
     */
    private String remainingAreas;

    /**
     * 轮次开始时间
     */
    private Date roundStartTime;

    /**
     * 轮次结束时间
     */
    private Date roundEndTime;

    /**
     * 区域编号
     */
    private Integer areaNumber;

    /**
     * IconUrl
     */
    private String iconUrl;

    /**
     * 区域ids
     */
    private String areaIds;



}
