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
 * 订单分账表实体类
 * 
 * @description 订单分账记录表，记录多商家订单的分账详情
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_order_split")
@AllArgsConstructor
@NoArgsConstructor
public class OrderSplit extends Model<OrderSplit> {

    private static final long serialVersionUID = 1L;

    /**
     * 分账ID
     * 自增长主键，唯一标识一条分账记录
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
     * 商家ID
     * 分账目标商家的唯一标识
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 商家名称
     * 商家的显示名称，冗余存储
     */
    @TableField("merchant_name")
    private String merchantName;

    /**
     * 分账类型
     * MERCHANT：商家分账，PLATFORM：平台分账
     */
    @TableField("split_type")
    private String splitType;

    /**
     * 分账金额
     * 实际分给商家或平台的金额
     */
    @TableField("split_amount")
    private BigDecimal splitAmount;

    /**
     * 分账比例（保留两位小数）
     * 该商家在订单中的分账比例
     */
    @TableField("split_rate")
    private BigDecimal splitRate;

    /**
     * 分账状态
     * WAIT：待分账，SUCCESS：分账成功，FAIL：分账失败
     */
    @TableField("split_status")
    private String splitStatus;

    /**
     * 第三方分账单号
     * 支付平台返回的分账交易流水号
     */
    @TableField("out_split_no")
    private String outSplitNo;

    /**
     * 分账完成时间
     * 分账成功完成的具体时间
     */
    @TableField("split_time")
    private LocalDateTime splitTime;

    /**
     * 分账失败原因
     * 分账失败时的详细错误信息
     */
    @TableField("fail_reason")
    private String failReason;

    /**
     * 创建时间
     * 分账记录创建的时间，自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 分账记录最后更新时间，自动更新
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 判断是否为商家分账
     */
    public boolean isMerchantSplit() {
        return "MERCHANT".equals(this.splitType);
    }

    /**
     * 判断是否为平台分账
     */
    public boolean isPlatformSplit() {
        return "PLATFORM".equals(this.splitType);
    }

    /**
     * 判断分账是否成功
     */
    public boolean isSplitSuccess() {
        return "SUCCESS".equals(this.splitStatus);
    }

    /**
     * 判断分账是否失败
     */
    public boolean isSplitFailed() {
        return "FAIL".equals(this.splitStatus);
    }

    /**
     * 判断是否待分账
     */
    public boolean isWaitingSplit() {
        return "WAIT".equals(this.splitStatus);
    }

    /**
     * 计算平台佣金比例
     */
    public BigDecimal getPlatformRate() {
        if (this.splitRate == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.ONE.subtract(this.splitRate);
    }

    /**
     * 根据订单总额计算应分账金额
     */
    public BigDecimal calculateSplitAmount(BigDecimal orderAmount) {
        if (this.splitRate == null || orderAmount == null) {
            return BigDecimal.ZERO;
        }
        return orderAmount.multiply(this.splitRate);
    }
} 