package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 活动场次实体类
 */
@Data
@TableName("zynn_activity_session")
public class ActivitySession {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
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
     * 场次在一天的排序
     */
    private Integer sort;


    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    private Integer isDeleted;

    /**
     * 打卡几个点
     */
    private Integer lockNum;
} 