package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 奖励凭证实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("zynn_activity_reward_voucher")
public class RewardVoucher {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 场次id
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 凭证编号（用于二维码）
     */
    @TableField("voucher_code")
    private String voucherCode;

    /**
     * 凭证状态：0-未使用，1-已使用，2-已过期
     */
    @TableField("status")
    private Integer status;

    /**
     * 奖励类型 小礼品 PHYSICAL、优惠券 VIRTUAL、积分 SERVICE等
     */
    @TableField("reward_type")
    private String rewardType;

    /**
     * 奖励描述
     */
    @TableField("reward_desc")
    private String rewardDesc;

    /**
     * 过期时间
     */
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /**
     * 核销商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 核销时间
     */
    @TableField("verify_time")
    private LocalDateTime verifyTime;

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
