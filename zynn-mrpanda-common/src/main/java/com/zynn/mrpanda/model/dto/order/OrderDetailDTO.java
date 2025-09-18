package com.zynn.mrpanda.model.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.OrderItem;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情DTO
 * 
 * @description 订单详细信息
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDetailDTO {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商户ID
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     *
     * 商家头像地址
     */
    private SimpleFileDTO coverFile;

    /**
     * 商品项数量
     */
    private Integer itemCategoryCount;

    /**
     * 订单状态
     */
    private String orderStatus;

    /**
     * 订单状态描述
     */
    private String orderStatusDesc;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 商品总金额
     */
    private BigDecimal goodsAmount;


    /**
     * 实际支付金额
     */
    private BigDecimal paymentAmount;

    /**
     * 货币类型
     */
    private String currency;

    /**
     * 支付方式
     */
    private String paymentChannel;

    /**
     * 第三方支付订单号
     */
    private String outTradeNo;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 订单商品说明
     */
    private String productDesc;

    /**
     * 积分
     */
    private BigDecimal pointNum;

    /**
     * 商品项
     */
    private List<ProductItem> productItems;

    /**
     * 使用优惠券金额
     */
    private BigDecimal couponAmount;

    /**
     * 用户名称
     */
    private String userNickname;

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

        /**
         * 商品值
         */
        private BigDecimal productValue;

        /**
         *  货币类型
         */
        private String currency;
    }


} 