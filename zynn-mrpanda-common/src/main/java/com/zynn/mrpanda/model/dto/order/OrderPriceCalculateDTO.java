package com.zynn.mrpanda.model.dto.order;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单价格计算DTO
 * 
 * @description 订单价格计算结果
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
public class OrderPriceCalculateDTO {

    /**
     * 商品总金额（未优惠前）
     */
    private BigDecimal goodsAmount;

    /**
     * 优惠券优惠金额
     */
    private BigDecimal couponDiscountAmount;


    /**
     * 订单总金额（优惠后）
     */
    private BigDecimal totalAmount;

    /**
     * 实际支付金额
     */
    private BigDecimal paymentAmount;

    /**
     * 使用的优惠券数量
     */
    private Integer couponCount;

} 