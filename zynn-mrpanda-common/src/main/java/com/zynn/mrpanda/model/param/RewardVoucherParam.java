package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * 生成凭证请求DTO
 */
@Data
public class RewardVoucherParam {
    private Long userId;

    /**
     * 场次ID
     */
    private Long sessionId;
    /**
     * 奖励类型
     * 如：小礼品 PHYSICAL、优惠券 VIRTUAL、积分 SERVICE等
     */
    private String rewardType;
    /**
     * 奖励描述
     * 具体的奖励内容说明
     */
    private String rewardDesc;

    /**
     * 有效期天数，默认30天
     */
    private Integer validDays = 30;

}
