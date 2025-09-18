package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.points.DividendRedisService;

import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 积分分红服务接口
 */
public interface DividendService {

    /**
     * 订单用户外的用户分红积分策略
     * @param order
     * @return
     */
    public boolean recordOrderDividend(Order order);

    /**
     * 订单用户内的用户分红积分策略
     * @param order
     * @return
     */
    public boolean recordOrderInnerDividend(Order order);


    /**
     * 执行分红积分结算
     * @return 结算结果统计
     */
    SettlementResult settleDividendPoints();

    /**
     * 获取用户待发放分红积分（实时计算）
     * @param userId 用户ID
     * @return 待发放分红积分
     */
    BigDecimal getUserPendingDividendPoints(Long userId);

    /**
     * 获取用户已发放的分红积分总量
     * @param userId 用户ID
     * @return 已发放分红积分
     */
    BigDecimal getUserTotalDividendPoints(Long userId);

    /**
     * 获取分红积分池统计信息
     * @return 统计信息
     */
    DividendRedisService.DividendStatistics getDividendStatistics();

    /**
     * 获取用户消费占比
     * @param userId 用户ID
     * @return 消费占比
     */
    BigDecimal getUserConsumptionRatio(Long userId);

    /**
     * 结算结果类
     */
    class SettlementResult {
        private int settledUserCount;
        private BigDecimal totalSettledPoints;
        private boolean success;
        private String message;

        public SettlementResult(int settledUserCount, BigDecimal totalSettledPoints, boolean success, String message) {
            this.settledUserCount = settledUserCount;
            this.totalSettledPoints = totalSettledPoints;
            this.success = success;
            this.message = message;
        }

        // Getters
        public int getSettledUserCount() { return settledUserCount; }
        public BigDecimal getTotalSettledPoints() { return totalSettledPoints; }
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }


}
