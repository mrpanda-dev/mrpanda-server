package com.zynn.mrpanda.api.scheduled;

import com.zynn.mrpanda.service.ConsumptionStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 统计消费金额
 */
@Slf4j
@Component
public class ConsumptionSyncScheduledTask {

    @Autowired
    private ConsumptionStatisticsService consumptionStatisticsService;


//    /**
//     * 每30分钟同步一次消费数据到数据库
//     */
//    @Scheduled(cron = "0 */30 * * * ?")  // 每30分钟执行一次
//    public void syncConsumptionData() {
//        try {
//            log.info("开始执行消费数据同步定时任务");
//
//            consumptionStatisticsService.syncConsumptionDataToDatabase();
//
//            log.info("消费数据同步定时任务执行完成");
//        } catch (Exception e) {
//            log.error("消费数据同步定时任务执行失败", e);
//        }
//    }
}
