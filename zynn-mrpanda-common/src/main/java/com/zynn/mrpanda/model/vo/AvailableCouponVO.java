package com.zynn.mrpanda.model.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 可用优惠券VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AvailableCouponVO {

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型 AMOUNT：金额券，PERCENTAGE：折扣券
     */
    private String couponType;

    /**
     * 优惠券面值
     */
    private BigDecimal couponValue;

    /**
     * 使用门槛金额
     */
    private BigDecimal thresholdAmount;

    /**
     * 可用数量
     */
    private Integer availableCount;

    /**
     * 有效期至
     */
    private LocalDateTime expireTime;

    /**
     * 优惠券描述
     */
    private String description;

}