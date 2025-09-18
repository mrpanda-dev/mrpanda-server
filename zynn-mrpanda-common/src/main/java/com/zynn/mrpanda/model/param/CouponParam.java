package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/7/7
 * @description:
 */
@Data
public class CouponParam {

    /**
     * 优惠券id
     */
    private Long couponId;

    /**
     * 优惠券数量
     */
    private Integer buyCouponCount;

}
