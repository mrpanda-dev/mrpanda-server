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
 * 任务参与记录表
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_task_participation")
@AllArgsConstructor
@NoArgsConstructor
public class TaskParticipation extends Model<TaskParticipation> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 参与时间
     */
    @TableField("participate_time")
    private LocalDateTime participateTime;

    /**
     * 完成时间
     */
    @TableField("complete_time")
    private LocalDateTime completeTime;

    /**
     * 奖励发放时间
     */
    @TableField("reward_time")
    private LocalDateTime rewardTime;

    /**
     * 参与状态：1-进行中,2-任务完成待领奖励,3-已领取奖励，4-任务失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 获得积分
     */
    @TableField("reward_points")
    private Integer rewardPoints;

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
     * 已完成的商品数量（累计购买数量）
     * @return
     */
    @TableField("completed_quantity")
    private Integer completeQuantity;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}
