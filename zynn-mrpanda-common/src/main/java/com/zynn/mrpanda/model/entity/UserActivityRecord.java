package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户活动记录实体类
 */
@Data
@TableName("zynn_activity_user_record")
public class UserActivityRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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

//    /**
//     * 当前轮次
//     */
//    private Integer currentRound;

//    /**
//     * 选择的区域ID
//     */
//    private Long areaId;

//    /**
//     * 是否锁定位置：0-未锁定，1-已锁定
//     */
//    private Integer isLocationLocked;
//
//    /**
//     * 用户当前经度
//     */
//    private Double userLongitude;
//
//    /**
//     * 用户当前纬度
//     */
//    private Double userLatitude;

    /**
     * 状态：0-进行中，1-已淘汰，2-获胜
     */
    private Integer status;

    /**
     * 获得积分
     */
    private Integer earnedPoints;

    /**
     * 进入游戏时间
     */
    private Date enterTime;

//    /**
//     * 锁定位置时间
//     */
//    private Date lockLocationTime;

    /**
     * 结束时间
     */
    private Date endTime;

//    /**
//     * 楼层
//     */
//    private Integer floorNum;
//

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
} 