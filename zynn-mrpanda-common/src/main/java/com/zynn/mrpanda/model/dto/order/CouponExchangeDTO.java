package com.zynn.mrpanda.model.dto.order;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 积分兑换优惠券DTO
 * 
 * @description 用户使用积分兑换优惠券的参数
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
public class CouponExchangeDTO {

    /**
     * 优惠券ID
     */
    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;

    /**
     * 兑换数量
     */
    @NotNull(message = "兑换数量不能为空")
    @Positive(message = "兑换数量必须大于0")
    private Integer exchangeCount;

    /**
     * 兑换所需积分
     */
    @NotNull(message = "兑换积分不能为空")
    @Positive(message = "兑换积分必须大于0")
    private Integer requiredPoints;
} 