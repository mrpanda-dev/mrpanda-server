package com.zynn.mrpanda.model.dto.activity;

import lombok.Data;

import java.util.Date;

/**
 * 活动区域DTO
 */
@Data
public class ActivityAreaDTO {

    /**
     * 区域ID
     */
    private Long id;

    /**
     * 活动ID
     */
    private Long activityId;
    
    /**
     * 场次ID
     */
    private Long sessionId;

    /**
     * 区域编号（1-6）
     */
    private Integer areaNumber;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 区域图片URL
     */
    private String imageUrl;

    /**
     * 区域经度
     */
    private Double longitude;

    /**
     * 区域纬度
     */
    private Double latitude;

    /**
     * 安全圈半径（米）
     */
    private Double radius;
    
    /**
     * 区域开始时间
     */
    private Date startTime;
    
    /**
     * 区域结束时间
     */
    private Date endTime;
    
    /**
     * 是否被淘汰：0-未淘汰，1-已淘汰
     */
    private Integer isEliminated;

    /**
     * 当前伦次
     */
    private Integer round;

} 