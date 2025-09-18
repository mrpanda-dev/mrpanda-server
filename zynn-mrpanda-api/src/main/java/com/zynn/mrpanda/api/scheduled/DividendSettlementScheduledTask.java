package com.zynn.mrpanda.api.scheduled;

/**
 * @author caibq
 * @date 2025/6/17
 * @description:
 */

import com.zynn.mrpanda.service.DividendService;
import com.zynn.mrpanda.service.impl.DividendServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 分红积分结算定时任务
 */
@Slf4j
@Component
public class DividendSettlementScheduledTask {
    @Resource
    private DividendService dividendService;

    @Resource
    private DividendServiceImpl dividendServiceImpl;

//    /**
//     * 整点开始执行一次分红积分结算
//     */
//    @Scheduled(cron = "0 0 * * * ?")
//    public void settlePendingDividends() {
//        try {
//            log.info("开始执行待发放分红积分结算定时任务");
//            DividendService.SettlementResult result = dividendService.settleDividendPoints();
//
//            if (result.isSuccess()) {
//                log.info("待发放分红积分结算成功：{}", result.getMessage());
//            } else {
//                log.error("待发放分红积分结算失败：{}", result.getMessage());
//            }
//        } catch (Exception e) {
//            log.error("待发放分红积分结算定时任务执行异常", e);
//        }
//    }




}
