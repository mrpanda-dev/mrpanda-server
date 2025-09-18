package com.zynn.mrpanda.model.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单提交结果DTO
 * 
 * @description 订单提交成功后返回的结果
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResultDTO {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 商品总金额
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
     * 订单总金额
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
     * 支付方式
     */
    private String paymentChannel;

    /**
     * 订单过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 二维码base64编码
     */
    private String qrCodeBase64;

    /**
     * 商品项
     */
    private List<ProductItem> productItems;

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    public  static class ProductItem {
        /**
         * 商品名称
         */
        private String productName;

        /**
         * 商品图片
         */
        private SimpleFileDTO productCoverFile;
        /**
         * 商品价格
         */
        private BigDecimal productPrice;
        /**
         * 商品数量
         */
        private Integer productCount;
    }


//    /**
//     * 使用的优惠券详情
//     */
//    private List<OrderCouponDetailDTO> couponDetails;
//
//    /**
//     * 分账信息
//     */
//    private List<OrderSplitDetailDTO> splitDetails;
//
//    /**
//     * 优惠券使用详情DTO
//     */
//    @Data
//    public static class OrderCouponDetailDTO {
//        /**
//         * 优惠券ID
//         */
//        private Long couponId;
//
//        /**
//         * 优惠券编码
//         */
//        private String couponCode;
//
//        /**
//         * 优惠券名称
//         */
//        private String couponName;
//
//        /**
//         * 优惠券类型
//         */
//        private String couponType;
//
//        /**
//         * 可抵扣金额
//         */
//        private BigDecimal availableDiscountAmount;
//
//        /**
//         * 使用状态
//         */
//        private String useStatus;
//    }
//
//    /**
//     * 分账详情DTO
//     */
//    @Data
//    public static class OrderSplitDetailDTO {
//        /**
//         * 商家ID
//         */
//        private Long merchantId;
//
//        /**
//         * 商家名称
//         */
//        private String merchantName;
//
//        /**
//         * 分账金额
//         */
//        private BigDecimal splitAmount;
//
//        /**
//         * 分账比例
//         */
//        private BigDecimal splitRate;
//
//        /**
//         * 分账类型
//         */
//        private String splitType;
//    }
} 