package com.zynn.mrpanda.model.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分变动消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsChangeMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息ID（用于幂等性）
     */
    private String messageId;

    /**
     * 用户ID 这个用户id是账户id
     */
    private Long userId;

//    /**
//     * 商家ID（可选）
//     */
//    private Long merchantId;

    /**
     * 积分变动数量（正数为增加，负数为减少）
     */
    private BigDecimal pointsChange;

    /**
     * 记录类型：1-用户任务获得，2-用户消费扣除，3-商家购买，4-商家消费扣除，5-系统赠送，6-分红
     *
     */
    private Integer recordType;

    /**
     * 积分来源类型：TASK-任务，PURCHASE-购买，CONSUME-消费，REWARD-奖励，SYSTEM-系统
     */
    private String sourceType;

    /**
     * 来源ID（任务ID、订单ID、活动ID等）
     */
    private Long sourceId;

    /**
     * 记录标题
     */
    private String title;

    /**
     * 详细描述
     */
    private String description;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 消息创建时间
     */
    private LocalDateTime createTime;

    /**
     * 业务类型（用于区分不同场景）
     */
    private String businessType;

    /**
     * 积分操作类型 '积分操作类型：ADD-增加积分，DEDUCT-减少积分，FREEZE-冻结积分，UNFREEZE-解冻积分'
     */
    private String operationType;




}
