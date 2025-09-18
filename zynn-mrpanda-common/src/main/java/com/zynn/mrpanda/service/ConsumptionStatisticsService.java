package com.zynn.mrpanda.service;

import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 消费统计服务
 */
public interface ConsumptionStatisticsService {
    /**
     * 记录用户消费
     * @param userId 用户ID
     * @param amount 消费金额
     * @return 是否成功
     */
    boolean recordConsumption(Long userId, BigDecimal amount);

    /**
     * 获取平台总消费
     */
    BigDecimal getPlatformTotalConsumption();

    /**
     * 获取用户总消费
     */
    BigDecimal getUserTotalConsumption(Long userId);

    /**
     * 同步Redis数据到MySQL
     */
    void syncConsumptionDataToDatabase();


}
