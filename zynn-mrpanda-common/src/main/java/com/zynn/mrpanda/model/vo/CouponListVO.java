package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author caibq
 * @date 2025/7/7
 * @description: 优惠券展示vo
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CouponListVO {

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 优惠券编码
     */
    private String couponCode;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型
     * AMOUNT：抵扣券
     * PERCENTAGE：折扣券（预留）
     */
    private String couponType;

    /**
     * 优惠券类型显示名称
     */
    private String couponTypeDisplay;

    /**
     * 优惠券面额
     */
    private BigDecimal couponValue;

    /**
     * 面额显示文本（如：¥10、8折）
     */
    private String valueDisplay;

    /**
     * 使用门槛金额
     */
    private BigDecimal minAmount;

    /**
     * 门槛显示文本（如：满100可用、无门槛）
     */
    private String minAmountDisplay;

    /**
     * 用户持有数量
     */
    private Integer holdCount;

    /**
     * 是否可兑换
     */
    private Boolean canExchange;

    /**
     * 兑换所需积分
     */
    private Integer exchangePoints;

    /**
     * 失效时间
     */
    private LocalDateTime endTime;

    /**
     * 商家ID（0为平台券）
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 优惠券状态
     */
    private String status;

}
