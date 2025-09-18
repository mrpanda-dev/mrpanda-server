package com.zynn.mrpanda.model.dto.order;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单确认DTO
 * 
 * @description 订单确认时返回的详细信息
 */
@Data
public class OrderConfirmDTO {

    /**
     * 商品总金额（未优惠前）
     */
    private BigDecimal goodsAmount;

    /**
     * 优惠券优惠金额
     */
    private BigDecimal couponDiscountAmount;

    /**
     * 其他优惠金额
     */
    private BigDecimal otherDiscountAmount;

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

    /**
     * 预计订单过期时间（30分钟后）
     */
    private LocalDateTime estimatedExpireTime;

    /**
     * 商品明细
     */
    private List<OrderItemConfirmDTO> items;

    /**
     * 优惠券使用详情
     */
    private List<CouponUsageDetailDTO> couponUsageDetails;

    /**
     * 分账预览信息
     */
    private List<OrderSplitPreviewDTO> splitPreview;

    /**
     * 商品确认明细DTO
     */
    @Data
    public static class OrderItemConfirmDTO {
        /**
         * 商品ID
         */
        private Long itemId;

        /**
         * 商品名称
         */
        private String itemName;

        /**
         * 商家ID
         */
        private Long merchantId;

        /**
         * 商家名称
         */
        private String merchantName;

        /**
         * SKU规格信息
         */
        private String skuSpec;

        /**
         * 商品图片
         */
        private String itemImage;

        /**
         * 购买数量
         */
        private Integer itemCount;

        /**
         * 商品原价
         */
        private BigDecimal originalPrice;

        /**
         * 商品单价
         */
        private BigDecimal itemPrice;

        /**
         * 商品总价
         */
        private BigDecimal totalPrice;

        /**
         * 商品类型
         */
        private String itemType;
    }

    /**
     * 优惠券使用详情DTO
     */
    @Data
    public static class CouponUsageDetailDTO {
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
         */
        private String couponType;

        /**
         * 优惠券面额
         */
        private BigDecimal couponValue;

        /**
         * 可抵扣金额
         */
        private BigDecimal availableDiscountAmount;

        /**
         * 是否可用
         */
        private Boolean canUse;

        /**
         * 不可用原因
         */
        private String unusableReason;

        /**
         * 使用顺序
         */
        private Integer useOrder;
    }

    /**
     * 分账预览DTO
     */
    @Data
    public static class OrderSplitPreviewDTO {
        /**
         * 商家ID
         */
        private Long merchantId;

        /**
         * 商家名称
         */
        private String merchantName;

        /**
         * 商家商品总金额
         */
        private BigDecimal merchantGoodsAmount;

        /**
         * 分账金额
         */
        private BigDecimal splitAmount;

        /**
         * 分账比例
         */
        private BigDecimal splitRate;

        /**
         * 平台佣金
         */
        private BigDecimal platformCommission;

        /**
         * 分账类型
         */
        private String splitType;
    }
} 