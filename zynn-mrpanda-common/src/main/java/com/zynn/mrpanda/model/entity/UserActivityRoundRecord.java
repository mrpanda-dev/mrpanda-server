package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.util.Date;
/**
 * @author caibq
 * @date 2025/6/30
 * @description: 用户活动轮次记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_activity_user_round_record")
@AllArgsConstructor
@NoArgsConstructor
public class UserActivityRoundRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（冗余字段，便于查询）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 活动ID（冗余字段）
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 场次ID（冗余字段）
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 游戏轮次（1,2,3,4,5）
     */
    @TableField("game_round")
    private Integer gameRound;

    /**
     * 选择的区域ID
     */
    @TableField("area_id")
    private Long areaId;

    /**
     * 区域编号
     */
    @TableField("area_number")
    private Integer areaNumber;

    /**
     * 用户锁定经度
     */
    @TableField("user_longitude")
    private Double userLongitude;

    /**
     * 用户锁定纬度
     */
    @TableField("user_latitude")
    private Double userLatitude;

    /**
     * 楼层号
     */
    @TableField("floor_num")
    private Integer floorNum;

    /**
     * 锁定位置时间
     */
    @TableField("lock_time")
    private Date lockTime;

    /**
     * 本轮状态：0-未锁定，1-已锁定，2-被淘汰，3-轮次获胜
     */
    @TableField("round_status")
    private Integer roundStatus;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;
}
