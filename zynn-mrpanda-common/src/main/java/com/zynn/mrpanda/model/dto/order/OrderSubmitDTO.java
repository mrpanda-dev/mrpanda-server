package com.zynn.mrpanda.model.dto.order;

import com.zynn.mrpanda.model.entity.OrderCoupon;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单提交DTO
 * 
 * @description 用户提交订单时的参数
 */
@Data
public class OrderSubmitDTO {


    /**
     * 订单号
     */
    @NotEmpty(message = "商品订单号不能为空")
    private String orderNo;

    /**
     * 商品列表
     */
    @NotEmpty(message = "商品列表不能为空")
    @Valid
    private List<OrderItemDTO> items;

    /**
     * 使用的优惠券ID列表
     */
    private List<OrderCouponDTO> orderCoupons;

    /**
     * 订单类型
     */
    private String orderType = "NORMAL";

    /**
     * 订单来源
     */
    private String source = "APP";

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500字符")
    private String remark;

    /**
     * 用户账户id  不用前端传递
     */
    private Long userId;

    /**
     * 支付方式
     */
//    @NotNull(message = "支付方式不能为空")
    private String paymentChannel;

    /****
     * 金额单位 HKD,USDT,P
     */
    private String currency;


    /**
     * 订单商品DTO
     */
    @Data
    public static class OrderItemDTO {
        
        /**
         * 商品ID
         */
        @NotNull(message = "商品ID不能为空")
        private Long itemId;

        /**
         * 商品名称  不需要前端传递
         */
//        @NotEmpty(message = "商品名称不能为空")
        private String itemName;

        /**
         * 商家ID
         */
        private Long merchantId;

        /**
         * 商品分类ID 不需要前端传递
         */
        private Long categoryId;

        /**
         * 购买数量
         */
        @NotNull(message = "购买数量不能为空")
        private Integer itemCount;


        /**
         * 商品单价 不需要前端传递
         */
        private BigDecimal itemPrice;

        /**
         * 商品类型
         */
        private String itemType = "NORMAL";
    }

    @Data
    public static class OrderCouponDTO {
        /**
         * 优惠券ID
         */
        private Long couponId;

        /**
         * 优惠券数量
         */
        private Integer couponCount;
    }
} 