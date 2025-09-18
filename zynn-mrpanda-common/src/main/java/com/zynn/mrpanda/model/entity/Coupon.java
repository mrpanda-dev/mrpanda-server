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
 * 优惠券表实体类
 * 
 * @description 优惠券主表，定义优惠券的基本信息和使用规则
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_coupon")
@AllArgsConstructor
@NoArgsConstructor
public class Coupon extends Model<Coupon> {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券ID
     * 自增长主键，全局唯一标识一张优惠券
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券编码
     * 全局唯一的优惠券业务编码
     * 用户可通过此编码兑换优惠券
     * 格式建议：COUPON + 时间戳 + 随机数
     */
    @TableField("coupon_code")
    private String couponCode;

    /**
     * 优惠券名称
     * 优惠券的显示名称，用于前端展示
     * 如：新用户专享券、满100减20券等
     */
    @TableField("coupon_name")
    private String couponName;

    /**
     * 优惠券类型
     * AMOUNT：金额券 - 直接减免固定金额
     * PERCENTAGE：折扣券 - 按百分比打折
     */
    @TableField("coupon_type")
    private String couponType;

    /**
     * 优惠券面额
     * 金额券：具体的减免金额，如20.00表示减免20元
     * 折扣券：折扣比例，如0.80表示8折（80%）
     */
    @TableField("coupon_value")
    private BigDecimal couponValue;

    /**
     * 使用门槛金额
     * 订单总额需要达到的最低金额才能使用该优惠券
     * 0.00表示无门槛，任意金额都可使用
     */
    @TableField("min_amount")
    private BigDecimal minAmount;

    /**
     * 最大优惠金额
     * 折扣券专用，限制最大优惠金额
     * 如：5折优惠券最多只能优惠50元
     * 金额券该字段为空
     */
    @TableField("max_discount_amount")
    private BigDecimal maxDiscountAmount;

    /**
     * 发行商家ID
     * 0：平台券 - 平台发放的通用优惠券
     * >0：商家券 - 特定商家发放的优惠券，只能在该商家使用
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 生效时间
     * 优惠券开始有效的时间
     * 用户只能在此时间之后使用优惠券
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 失效时间
     * 优惠券过期的时间
     * 超过此时间优惠券自动失效，无法使用
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 优惠券状态
     * ACTIVE：有效 - 正常可用的优惠券
     * INACTIVE：无效 - 已停用的优惠券
     */
    @TableField("status")
    private String status;

    /**
     * 创建时间
     * 优惠券创建的时间，自动填充
     * 用于数据统计和管理
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 优惠券信息最后修改时间，自动更新
     * 用于变更追踪和数据同步
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标识
     * 0：正常 - 优惠券有效
     * 1：已删除 - 软删除，数据保留但不显示
     */
    @TableField("deleted")
    private Integer deleted;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 判断是否为平台券
     * @return true-平台券，false-商家券
     */
    public boolean isPlatformCoupon() {
        return this.merchantId == null || this.merchantId.equals(0L);
    }

    /**
     * 判断是否为金额券
     * @return true-金额券，false-折扣券
     */
    public boolean isAmountCoupon() {
        return "AMOUNT".equals(this.couponType);
    }

    /**
     * 判断是否为折扣券
     * @return true-折扣券，false-金额券
     */
    public boolean isPercentageCoupon() {
        return "PERCENTAGE".equals(this.couponType);
    }

    /**
     * 判断优惠券是否有效
     * @return true-有效，false-无效
     */
    public boolean isActive() {
        return "ACTIVE".equals(this.status);
    }

    /**
     * 判断优惠券是否在有效期内
     * @return true-在有效期内，false-已过期或未到生效时间
     */
    public boolean isInValidTime() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(this.startTime) && now.isBefore(this.endTime);
    }

    /**
     * 计算优惠金额
     * @param orderAmount 订单金额
     * @return 优惠金额
     */
    public BigDecimal calculateDiscountAmount(BigDecimal orderAmount) {
        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // 检查使用门槛
        if (minAmount != null && orderAmount.compareTo(minAmount) < 0) {
            return BigDecimal.ZERO;
        }

        if (isAmountCoupon()) {
            // 金额券：直接返回面额
            return couponValue;
        } else if (isPercentageCoupon()) {
            // 折扣券：按比例计算
            BigDecimal discountAmount = orderAmount.multiply(BigDecimal.ONE.subtract(couponValue));
            
            // 检查最大优惠金额限制
            if (maxDiscountAmount != null && discountAmount.compareTo(maxDiscountAmount) > 0) {
                return maxDiscountAmount;
            }
            
            return discountAmount;
        }

        return BigDecimal.ZERO;
    }
} 