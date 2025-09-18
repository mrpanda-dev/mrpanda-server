package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/23
 * @description: 商家端首页仪表盘统计数据VO
 */
@Data
public class DashboardStatisticsVO {

    /**
     * 今日收入
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal todayIncome;

    /**
     * 昨日收入
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal yesterdayIncome;

    /**
     * 今日支付订单数
     */
    private Integer todayPaymentOrderCount;

    /**
     * 昨日支付订单数
     */
    private Integer yesterdayPaymentOrderCount;

    /**
     * 今日支付用户数
     */
    private Integer todayPaymentUserCount;

    /**
     * 昨日支付用户数
     */
    private Integer yesterdayPaymentUserCount;

    /**
     * 今日成功退款金额
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal todayRefundAmount;

    /**
     * 昨日成功退款金额
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal yesterdayRefundAmount;

    /**
     * 今日发布任务数
     */
    private Integer todayTaskCount;

    /**
     * 昨日发布任务数
     */
    private Integer yesterdayTaskCount;

    /**
     * 商家绑定的理事号
     */
    private String directorCode;
}
