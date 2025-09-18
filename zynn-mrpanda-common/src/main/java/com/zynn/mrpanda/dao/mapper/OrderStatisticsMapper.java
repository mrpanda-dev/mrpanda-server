package com.zynn.mrpanda.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author caibq
 * @date 2025/6/23
 * @description:
 */
@Mapper
public interface OrderStatisticsMapper {

    /**
     * 统计指定时间范围内的收入
     * @param merchantId 商家ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 收入金额
     */
    BigDecimal getTotalIncome(@Param("merchantId") Long merchantId,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间范围内的支付订单数
     * @param merchantId 商家ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    Integer getPaymentOrderCount(@Param("merchantId") Long merchantId,
                                 @Param("startTime") LocalDateTime startTime,
                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间范围内的支付用户数
     * @param merchantId 商家ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 用户数量
     */
    Integer getPaymentUserCount(@Param("merchantId") Long merchantId,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间范围内的退款金额
     * @param merchantId 商家ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 退款金额
     */
    BigDecimal getRefundAmount(@Param("merchantId") Long merchantId,
                               @Param("startTime") LocalDateTime startTime,
                               @Param("endTime") LocalDateTime endTime);




}
