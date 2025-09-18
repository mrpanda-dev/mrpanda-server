package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zynn.mrpanda.dao.mapper.PlatformConsumptionMapper;
import com.zynn.mrpanda.dao.mapper.UserConsumptionMapper;
import com.zynn.mrpanda.model.entity.PlatformConsumption;
import com.zynn.mrpanda.model.entity.UserConsumption;
import com.zynn.mrpanda.service.ConsumptionStatisticsService;
import com.zynn.mrpanda.service.PlatformConsumptionService;
import com.zynn.mrpanda.service.UserConsumptionService;
import com.zynn.mrpanda.service.comsumption.ConsumptionRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 消费统计实现服务类
 */
@Slf4j
@Service
public class ConsumptionStatisticsServiceImpl implements ConsumptionStatisticsService {

    @Resource
    private ConsumptionRedisService consumptionRedisService;

    @Resource
    private PlatformConsumptionService platformConsumptionService;

    @Resource
    private UserConsumptionService userConsumptionService;


    @Override
    public boolean recordConsumption(Long userId, BigDecimal amount) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("记录消费参数无效：userId={}, amount={}", userId, amount);
            return false;
        }
        ConsumptionRedisService.ConsumptionResult result = consumptionRedisService.addConsumption(userId, amount);

        if (result.isSuccess()) {
            log.info("用户{}消费{}元记录成功", userId, amount);
            return true;
        } else {
            log.error("用户{}消费{}元记录失败：{}", userId, amount, result.getMessage());
            return false;
        }
    }

    @Override
    public BigDecimal getPlatformTotalConsumption() {
        return consumptionRedisService.getPlatformTotalConsumption();
    }

    @Override
    public BigDecimal getUserTotalConsumption(Long userId) {
        return consumptionRedisService.getUserTotalConsumption(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncConsumptionDataToDatabase() {
        // 获取同步锁，防止重复同步
        if (!consumptionRedisService.setSyncFlag(30)) {
            log.info("消费数据同步任务正在进行中，跳过本次同步");
            return;
        }

        try {
            log.info("开始同步消费数据到数据库");

            // 1. 同步平台总消费
            syncPlatformConsumption();

            // 2. 同步用户消费数据
            syncUserConsumptions();

            log.info("消费数据同步完成");

        } catch (Exception e) {
            log.error("消费数据同步失败", e);
            throw e;
        } finally {
            // 清除同步标识
            consumptionRedisService.clearSyncFlag();
        }
    }
    /**
     * 同步平台总消费
     */
    private void syncPlatformConsumption() {
        try {
            BigDecimal redisTotalAmount = consumptionRedisService.getPlatformTotalConsumption();

            if (redisTotalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                log.info("平台总消费为0，跳过同步");
                return;
            }

            // 查询或创建平台消费记录
            PlatformConsumption platformConsumption = platformConsumptionService.list().stream()
                    .findFirst().orElse(null);

            if (platformConsumption == null) {
                // 创建新记录
                platformConsumption = new PlatformConsumption();
                platformConsumption.setTotalAmount(redisTotalAmount);
                platformConsumptionService.save(platformConsumption);
                log.info("创建平台消费记录，总金额：{}", redisTotalAmount);
            } else {
                // 更新现有记录
                platformConsumption.setTotalAmount(redisTotalAmount);
                platformConsumptionService.updateById(platformConsumption);
                log.info("更新平台消费记录，总金额：{}", redisTotalAmount);
            }

        } catch (Exception e) {
            log.error("同步平台总消费失败", e);
            throw e;
        }
    }

    /**
     * 同步用户消费数据
     */
    private void syncUserConsumptions() {
        try {
            Map<Long, BigDecimal> userConsumptions = consumptionRedisService.getAllUserConsumptions();

            if (userConsumptions.isEmpty()) {
                log.info("无用户消费数据，跳过同步");
                return;
            }

            int syncCount = 0;
            for (Map.Entry<Long, BigDecimal> entry : userConsumptions.entrySet()) {
                Long userId = entry.getKey();
                BigDecimal totalAmount = entry.getValue();

                try {
                    // 查询现有用户消费记录
                    LambdaQueryWrapper<UserConsumption> wrapper = new LambdaQueryWrapper<UserConsumption>()
                            .eq(UserConsumption::getUserId, userId);
                    UserConsumption userConsumption = userConsumptionService.getOne(wrapper);

                    if (userConsumption == null) {
                        // 创建新记录
                        userConsumption = new UserConsumption();
                        userConsumption.setUserId(userId);
                        userConsumption.setTotalAmount(totalAmount);
                        userConsumptionService.save(userConsumption);
                    } else {
                        // 更新现有记录
                        userConsumption.setTotalAmount(totalAmount);
                        userConsumptionService.updateById(userConsumption);
                    }

                    syncCount++;
                } catch (Exception e) {
                    log.error("同步用户{}消费数据失败", userId, e);
                }
            }

            log.info("用户消费数据同步完成，同步{}条记录", syncCount);

        } catch (Exception e) {
            log.error("同步用户消费数据失败", e);
            throw e;
        }
    }



}
