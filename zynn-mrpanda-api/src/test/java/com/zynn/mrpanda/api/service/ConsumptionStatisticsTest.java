package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.service.ConsumptionStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/18
 * @description: 消费统计测试类
 */
@Slf4j
public class ConsumptionStatisticsTest extends BaseTest {


    @Resource
    private ConsumptionStatisticsService consumptionStatisticsService;

    @Test
    public void testRecordConsumption() {
        boolean result = consumptionStatisticsService.recordConsumption(6L, new BigDecimal("100"));
        log.info("result: {}", result);
    }
    @Test
    public void syncConsumptionDataToDatabase() {
        consumptionStatisticsService.syncConsumptionDataToDatabase();
    }


}
