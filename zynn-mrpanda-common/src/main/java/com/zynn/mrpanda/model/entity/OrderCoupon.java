package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单优惠券关联表实体类
 * 
 * @description 记录订单使用的优惠券明细，支持一个订单使用多张优惠券
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_order_coupon")
@AllArgsConstructor
@NoArgsConstructor
public class OrderCoupon extends Model<OrderCoupon> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单优惠券关联主键ID
     * 自增长主键，唯一标识一条订单优惠券使用记录
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单号
     * 关联订单主表的业务订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户账户ID
     * 使用优惠券的用户ID，与订单保持一致
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 优惠券ID
     * 关联优惠券主表，获取优惠券基本信息
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 用户优惠券ID
     * 关联用户优惠券表，记录具体使用的是哪张用户优惠券
     */
    @TableField("user_coupon_id")
    private Long userCouponId;

    /**
     * 优惠券编码
     * 冗余存储优惠券编码，便于查询和展示
     */
    @TableField("coupon_code")
    private String couponCode;

    /**
     * 优惠券名称
     * 冗余存储优惠券名称，便于订单详情展示
     */
    @TableField("coupon_name")
    private String couponName;

    /**
     * 优惠券类型
     * AMOUNT：金额券，PERCENTAGE：折扣券
     */
    @TableField("coupon_type")
    private String couponType;

    /**
     * 优惠券可抵扣金额
     * 根据优惠券规则计算出的理论最大抵扣金额
     */
    @TableField("available_discount_amount")
    private BigDecimal availableDiscountAmount;

    /**
     * 使用顺序
     * 多张优惠券的使用顺序，从1开始
     */
    @TableField("use_order")
    private Integer useOrder;

    /**
     * 使用状态
     * SUCCESS：成功使用，FAILED：使用失败，PARTIAL：部分使用
     */
    @TableField("use_status")
    private String useStatus;

    /**
     * 创建时间
     * 优惠券使用记录的创建时间，自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 判断是否为金额券
     */
    public boolean isAmountCoupon() {
        return "AMOUNT".equals(this.couponType);
    }

    /**
     * 判断是否为折扣券
     */
    public boolean isPercentageCoupon() {
        return "PERCENTAGE".equals(this.couponType);
    }

    /**
     * 判断是否成功使用
     */
    public boolean isUseSuccess() {
        return "SUCCESS".equals(this.useStatus);
    }

    /**
     * 判断是否部分使用（不找零）
     */
    public boolean isPartialUse() {
        return "PARTIAL".equals(this.useStatus);
    }

    /**
     * 判断是否使用失败
     */
    public boolean isUseFailed() {
        return "FAILED".equals(this.useStatus);
    }
} 