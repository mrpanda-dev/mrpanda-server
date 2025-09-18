package com.zynn.mrpanda.model.vo.activity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.Data;

import java.util.Date;

/**
 * 活动区域VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivityAreaVO {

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
     * 安全圈半径（米）
     */
    private Double radius;

    /**
     * 当前伦次
     */
    private Integer gameRound;

    /**
     * 轮次开始时间
     */
    @JsonFormat(pattern = "HH:mm:ss", timezone = "GMT+8")
    private Date roundStartTime;

    /**
     * 轮次结束时间
     */
    @JsonFormat(pattern = "HH:mm:ss", timezone = "GMT+8")
    private Date roundEndTime;

    /**
     * 区域编号
     */
    private Integer areaNumber;

    /**
     * 区域图片
     */
    private SimpleFileDTO areaImage;

    /**
     * 区域地址
     */
    private String address;

    /**
     * IconUrl
     */
    private String iconUrl;

    /**
     * 是否已维修
     */
    private Boolean isRepair =false;

    /***
     * 区域编号
     */
    private Integer areaCode;

} 