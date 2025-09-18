package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户优惠券表实体类
 * 
 * @description 用户优惠券关联表，记录用户拥有的优惠券及使用状态
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_user_coupon")
@AllArgsConstructor
@NoArgsConstructor
public class UserCoupon extends Model<UserCoupon> {

    private static final long serialVersionUID = 1L;

    /**
     * 用户优惠券ID
     * 自增长主键，唯一标识一个用户优惠券记录
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     * 拥有该优惠券的用户唯一标识
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 优惠券ID
     * 关联优惠券主表，获取优惠券详细信息
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 使用状态
     * UNUSED：未使用，USED：已使用，EXPIRED：已过期
     */
    @TableField("use_status")
    private String useStatus;

    /**
     * 使用时间
     * 用户使用该优惠券的具体时间
     */
    @TableField("use_time")
    private LocalDateTime useTime;

    /**
     * 使用的订单号
     * 使用该优惠券的订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 获取方式
     * SYSTEM：系统发放，EXCHANGE：积分兑换，ACTIVITY：活动获得
     */
    @TableField("get_type")
    private String getType;

    /**
     * 获取时间
     * 用户获得该优惠券的时间，自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 优惠券状态最后更新时间，自动更新
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 判断优惠券是否未使用
     */
    public boolean isUnused() {
        return "UNUSED".equals(this.useStatus);
    }

    /**
     * 判断优惠券是否已使用
     */
    public boolean isUsed() {
        return "USED".equals(this.useStatus);
    }

    /**
     * 判断优惠券是否已过期
     */
    public boolean isExpired() {
        return "EXPIRED".equals(this.useStatus);
    }

    /**
     * 判断是否为系统发放的优惠券
     */
    public boolean isSystemGiven() {
        return "SYSTEM".equals(this.getType);
    }

    /**
     * 判断是否为积分兑换的优惠券
     */
    public boolean isExchanged() {
        return "EXCHANGE".equals(this.getType);
    }

    /**
     * 判断是否为活动获得的优惠券
     */
    public boolean isFromActivity() {
        return "ACTIVITY".equals(this.getType);
    }
} 