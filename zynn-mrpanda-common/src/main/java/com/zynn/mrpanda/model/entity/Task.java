package com.zynn.mrpanda.model.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 任务表
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_task")
@AllArgsConstructor
@NoArgsConstructor
public class Task extends Model<Task> {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商家账户id
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 商品id
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 任务标题
     */
    @TableField("task_title")
    private String taskTitle;

    /**
     * 任务类型：CONSUMPTION:支付消费 NFC:NFC打卡
     */
    @TableField("task_type")
    private String taskType;

    /**
     * 任务条件描述
     */
    @TableField("task_condition")
    private String taskCondition;

    /**
     * 任务奖励积分
     */
    @TableField("reward_points")
    private Integer rewardPoints;

    /**
     * 参与人数上限
     */
    @TableField("max_participants")
    private Integer maxParticipants;

    /**
     * 当前参与人数
     */
    @TableField("current_participants")
    private Integer currentParticipants;

    /**
     * 完成任务人数
     */
    @TableField("completed_participants")
    private Integer completedParticipants;

    /**
     * 已发放积分总数
     */
    @TableField("total_reward_given")
    private Integer totalRewardGiven;

    /**
     * 任务时长(秒)
     */
    @TableField("task_duration")
    private Integer taskDuration;

    /**
     * 任务开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 任务结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 任务图片URL,多个用逗号分隔
     */
    @TableField("task_images")
    private String taskImages;

    /**
     * 任务状态：0-审核中 -1 审核失败 1-进行中,2-已结束
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否删除：0-否,1-是
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 商品数量
     * @return
     */
    @TableField("product_quantity")
    private Integer productQuantity;

    /**
     * 任务分类：PUBLIC-公共任务，CITY-城市任务，NODE-节点任务
     */
    @TableField("task_category")
    private String taskCategory;



    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}