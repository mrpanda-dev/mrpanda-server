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
 * 订单表
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_order")
@AllArgsConstructor
@NoArgsConstructor
public class Order extends Model<Order> {

    private static final long serialVersionUID=1L;

    /**
     * 订单id
     * 自增长主键，全局唯一标识一个订单
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单号
     * 业务订单号，全局唯一，用于对外展示和第三方交互
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户ID的账户id
     * 下单用户的唯一标识，关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 商户id的账户id
     * 商户ID，关联商户表
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 商品项数量
     * 订单中包含的不同商品的总数量
     */
    @TableField("item_category_count")
    private Integer itemCategoryCount;

    /**
     * 订单状态
     * WAITPAY：待支付，CANCEL：手动取消，COMPLETED：已支付，CANCELLED：超时未支付，SHIPPED:已发货,FROZEN:已冻结，REFUND:已退款
     */
    @TableField("order_status")
    private String orderStatus;

    /**
     * 订单类型
     * NORMAL:普通订单，VIP:会员订单
     */
    @TableField("order_type")
    private String orderType;

    /**
     * 商品总金额（未优惠前）
     * 所有商品的原价总额，未扣除任何优惠
     */
    @TableField("goods_amount")
    private BigDecimal goodsAmount;

    /**
     * 优惠券优惠金额
     * 使用优惠券减免的金额
     */
    @TableField("coupon_discount_amount")
    private BigDecimal couponDiscountAmount;

    /**
     * 其他优惠金额
     * 除优惠券外的其他优惠
     */
    @TableField("other_discount_amount")
    private BigDecimal otherDiscountAmount;

    /**
     * 订单总金额（优惠后）
     * 扣除所有优惠后的应付金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 实际支付金额
     * 用户最终实际支付的金额
     */
    @TableField("payment_amount")
    private BigDecimal paymentAmount;

    /**
     * 使用的优惠券数量
     * 本次订单使用的优惠券张数
     */
    @TableField("coupon_count")
    private Integer couponCount;

    /**
     * 货币
     * 订单金额的货币单位
     */
    @TableField("currency")
    private String currency;

    /**
     * 支付方式
     * ALIPAY：支付宝，WECHAT：微信，COUPON：优惠券完全抵扣
     */
    @TableField("payment_channel")
    private String paymentChannel;

    /**
     * 第三方支付订单号
     * 支付宝、微信等第三方平台返回的交易流水号
     */
    @TableField("out_trade_no")
    private String outTradeNo;

    /**
     * 支付时间
     * 第三方支付平台确认支付成功的时间
     */
    @TableField("payment_time")
    private LocalDateTime paymentTime;

    /**
     * 订单过期时间
     * 订单自动取消的截止时间
     */
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /**
     * 订单来源
     * PC, APP, WAP, WECHAT_MINI
     */
    @TableField("source")
    private String source;

    /**
     * 是否需要分账
     * 0：否，1：是
     */
    @TableField("need_split")
    private Integer needSplit;

    /**
     * 分账状态
     * WAIT：待分账，SUCCESS：分账成功，FAIL：分账失败
     */
    @TableField("split_status")
    private String splitStatus;

    /**
     * 分账时间
     * 分账完成的时间
     */
    @TableField("split_time")
    private LocalDateTime splitTime;

    /**
     * 该订单分账金额
     * 分账的总金额
     */
    @TableField("split_amount")
    private BigDecimal splitAmount;

    /**
     * 下单时间
     * 订单创建时间，自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 订单信息最后修改时间，自动更新
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;


    /**
     * 删除标识
     * 0：正常，1：已删除
     */
    @TableField("deleted")
    private Integer deleted;

    /**
     * 备注
     * 订单备注信息
     */
    @TableField("remark")
    private String remark;

    /**
     * 积分分账
     * @return
     */
    @TableField("order_points_split_amount")
    private BigDecimal orderPointsSplitAmount;

    /**
     * 分积分的状态
     * @return
     */
    @TableField("points_status")
    private String pointsStatus;

    /**
     * 核销状态
     * @return
     */
    @TableField("verify_status")
    private String verifyStatus;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }


}
