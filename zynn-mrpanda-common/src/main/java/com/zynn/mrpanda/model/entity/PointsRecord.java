package com.zynn.mrpanda.model.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("zynn_points_record")
public class PointsRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

//    /**
//     * 用户ID（用户相关操作）
//     */
//    @TableField("user_id")
//    private Long userId;
//
//    /**
//     * 商家ID（商家相关操作）
//     */
//    @TableField("merchant_id")
//    private Long merchantId;
    /**
     * 账户id
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 记录类型：1-用户任务获得，2-用户消费扣除，3-商家购买，4-商家消费扣除，5-系统赠送，6-系统回收
     */
    @TableField("record_type")
    private Integer recordType;

    /**
     * 积分变动数量（正数为增加，负数为减少）
     */
    @TableField("points_change")
    private BigDecimal pointsChange;

    /**
     * 变动前积分余额
     */
    @TableField("points_before")
    private BigDecimal pointsBefore;

    /**
     * 变动后积分余额
     */
    @TableField("points_after")
    private BigDecimal pointsAfter;

    /**
     * 积分来源类型：TASK-任务，PURCHASE-购买，CONSUME-消费，REWARD-奖励，REFUND-退款，SYSTEM-系统
     */
    @TableField("source_type")
    private String sourceType;

    /**
     * 来源ID（任务ID、订单ID、活动ID等）
     */
    @TableField("source_id")
    private Long sourceId;

    /**
     * 记录标题
     */
    @TableField("title")
    private String title;

    /**
     * 详细描述
     */
    @TableField("description")
    private String description;

    /**
     * 记录状态：0-无效，1-有效
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注信息
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作类型  积分操作类型：ADD-增加积分，DEDUCT-减少积分，FREEZE-冻结积分，UNFREEZE-解冻积分'
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
