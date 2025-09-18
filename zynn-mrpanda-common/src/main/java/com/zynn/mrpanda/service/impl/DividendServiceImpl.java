package com.zynn.mrpanda.service.impl;

import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.service.DividendService;
import com.zynn.mrpanda.service.PointsService;
import com.zynn.mrpanda.service.comsumption.ConsumptionRedisService;
import com.zynn.mrpanda.service.points.DividendRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 用户分红积分
 */
@Slf4j
@Service
public class DividendServiceImpl implements DividendService {

    @Resource
    private DividendRedisService dividendRedisService;

    @Resource
    private ConsumptionRedisService consumptionRedisService;

    @Resource
    private PointsService pointsService;


    /**
     * 计算订单用户外用户积分分红
     * @param order
     * @return
     */
    @Override
    public boolean recordOrderDividend(Order order) {
        Long orderUserId = order.getUserId();
        BigDecimal orderDividendPoints = order.getOrderPointsSplitAmount();
        BigDecimal consumptionAmount = order.getPaymentAmount();

        if (orderDividendPoints.compareTo(BigDecimal.ZERO) <= 0 ||
                consumptionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("记录订单分红金额无效：dividendPoints={}, amount={}", orderDividendPoints, consumptionAmount);
            return true;
        }

        try {
            BigDecimal platformConsumption = consumptionRedisService.getPlatformTotalConsumption();
            Map<Long, BigDecimal> allUserConsumptions = consumptionRedisService.getAllUserConsumptions();

            if (allUserConsumptions.isEmpty()) {
                log.info("平台暂无用户消费数据，无需处理分红");
                return true;
            }

            // 使用并行流处理用户分红计算
            List<DividendProcessResult> results = allUserConsumptions.entrySet()
                    .parallelStream()
                    .filter(entry -> !entry.getKey().equals(order.getUserId()))
                    .map(entry -> processSingleUserDividend(
                            entry.getKey(),
                            entry.getValue(),
                            platformConsumption,
                            orderDividendPoints,
                            consumptionAmount))
                    .collect(Collectors.toList());

            // 统计处理结果
            long successCount = results.stream().mapToLong(DividendProcessResult::getSuccessCount).sum();
            long failCount = results.stream().mapToLong(DividendProcessResult::getFailCount).sum();
            BigDecimal totalDividendPoints = results.stream()
                    .map(DividendProcessResult::getTotalDividendPoints)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            log.info("订单{}分红处理完成：成功{}个用户，失败{}个用户，总分红{}积分",
                    order.getId(), successCount, failCount, totalDividendPoints);

            // 如果失败比例过高，返回失败
            return failCount == 0 || (failCount * 1.0 / (successCount + failCount)) < 0.1;

        } catch (Exception e) {
            log.error("订单{}分红积分处理异常，订单用户：{}", order.getId(), orderUserId, e);
            return false;
        }
    }


    /**
     * 处理单个用户的分红计算
     * @param userId 用户ID
     * @param userConsumption 用户消费金额
     * @param platformConsumption 平台总消费
     * @param orderDividendPoints 订单分红积分
     * @param consumptionAmount 本次消费金额
     * @return 处理结果
     */
    private DividendProcessResult processSingleUserDividend(Long userId,
                                                            BigDecimal userConsumption,
                                                            BigDecimal platformConsumption,
                                                            BigDecimal orderDividendPoints,
                                                            BigDecimal consumptionAmount) {
        try {
            DividendRedisService.OrderDividendResult dividendResult =
                    dividendRedisService.calculateAndStoreDividend(userId, userConsumption, platformConsumption, orderDividendPoints);

            if (dividendResult.isSuccess()) {
                log.debug("用户{}订单分红积分处理成功，消费：{}元，本次分红：{}积分，待发放总计：{}积分",
                        userId, consumptionAmount, dividendResult.getThisDividendPoints(), dividendResult.getPendingTotal());

                return DividendProcessResult.success(dividendResult.getThisDividendPoints());
            } else {
                log.warn("用户{}订单分红积分计算失败：{}", userId, dividendResult.getMessage());
                return DividendProcessResult.failure();
            }
        } catch (Exception e) {
            log.error("用户{}分红处理异常", userId, e);
            return DividendProcessResult.failure();
        }
    }


    /**
     * 分红处理结果封装类
     */
    private static class DividendProcessResult {
        private final boolean success;
        private final BigDecimal dividendPoints;

        private DividendProcessResult(boolean success, BigDecimal dividendPoints) {
            this.success = success;
            this.dividendPoints = dividendPoints != null ? dividendPoints : BigDecimal.ZERO;
        }

        public static DividendProcessResult success(BigDecimal dividendPoints) {
            return new DividendProcessResult(true, dividendPoints);
        }

        public static DividendProcessResult failure() {
            return new DividendProcessResult(false, BigDecimal.ZERO);
        }

        public long getSuccessCount() {
            return success ? 1 : 0;
        }

        public long getFailCount() {
            return success ? 0 : 1;
        }

        public BigDecimal getTotalDividendPoints() {
            return success ? dividendPoints : BigDecimal.ZERO;
        }
    }



    /**
     * 直接给订单用户
     * @param order
     * @return
     */
    @Override
    public boolean recordOrderInnerDividend(Order order) {
        Long userId = order.getUserId();
        Long merchantId = order.getMerchantId();
        BigDecimal orderDividendPoints = order.getOrderPointsSplitAmount();
        BigDecimal consumptionAmount = order.getPaymentAmount();
        // 1. 先更新消费金额统计
        ConsumptionRedisService.ConsumptionResult consumptionResult =
                consumptionRedisService.addConsumption(userId, consumptionAmount);

        if (!consumptionResult.isSuccess()) {
            log.error("用户{}消费金额统计失败：{}", userId, consumptionResult.getMessage());
            return false;
        }

        // 2. 基于最新的消费数据计算分红积分
        BigDecimal userConsumption = consumptionResult.getUserTotal();
        BigDecimal platformConsumption = consumptionResult.getPlatformTotal();

        DividendRedisService.OrderDividendResult userDividendResult = dividendRedisService.calculateDividend(userId, userConsumption, platformConsumption, orderDividendPoints);

        // 3. 直接给订单用户加分红积分
        BigDecimal userDirectDividend = userDividendResult.getThisDividendPoints();

        if (userDirectDividend.compareTo(BigDecimal.ZERO) > 0) {
            PointsChangeMessage pointsChangeMessage = PointsChangeMessage.builder()
                    .userId(userId)
                    .pointsChange(userDirectDividend)
                    .recordType(PointsRecordTypeEnum.DIVIDEND.getCode())
                    .sourceType(PointsSourceTypeEnum.DIVIDEND.getCode())
                    .sourceId(order.getId())
                    .title("用户消费获得分红")
                    .description("用户消费获得分红")
                    .operationType(PointsOperationTypeEnum.ADD.getCode())
                    .build();

            pointsService.addPoints(pointsChangeMessage);

            PointsChangeMessage pointsChangeMessageMer = PointsChangeMessage.builder()
                    .userId(merchantId)
                    .pointsChange(userDirectDividend)
                    .recordType(PointsRecordTypeEnum.DIVIDEND.getCode())
                    .sourceType(PointsSourceTypeEnum.DIVIDEND.getCode())
                    .sourceId(order.getId())
                    .title("用户消费商家获得分红")
                    .description("用户消费商家获得分红")
                    .operationType(PointsOperationTypeEnum.ADD.getCode())
                    .build();
            pointsService.addPoints(pointsChangeMessageMer);
            log.info("订单{}分红积分直接发放成功：{}积分", order.getOrderNo(),userDirectDividend);
        }

        return true;
    }

    @Override
    public SettlementResult settleDividendPoints() {
        long startTime = System.currentTimeMillis();
        log.info("开始执行分红积分结算");

        try {
            // 1. 获取所有有待发放分红积分的用户
            Set<Long> pendingUserIds = dividendRedisService.getAllPendingDividendUserIds();
            if (pendingUserIds.isEmpty()) {
                log.info("无待发放分红积分，跳过结算");
                return new SettlementResult(0, BigDecimal.ZERO, true, "无待发放分红积分");
            }

            log.info("开始结算{}个用户的待发放分红积分", pendingUserIds.size());

            // 2. 批量获取用户待发放分红积分
            Map<Long, BigDecimal> userPendingDividends = dividendRedisService.batchGetUserPendingDividends(pendingUserIds);

            int settledCount = 0;
            BigDecimal totalSettledPoints = BigDecimal.ZERO;

            // 3. 遍历用户进行积分发放
            for (Map.Entry<Long, BigDecimal> entry : userPendingDividends.entrySet()) {
                Long userId = entry.getKey();
                BigDecimal pendingPoints = entry.getValue();

                try {
                    if (pendingPoints.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }


                    boolean giveSuccess = pointsService.addPoints(
                            PointsChangeMessage.builder()
                                    .userId(userId)
                                    .pointsChange(pendingPoints)
                                    .recordType(PointsRecordTypeEnum.DIVIDEND.getCode())
                                    .sourceType(PointsSourceTypeEnum.DIVIDEND.getCode())
                                    .sourceId(0L)
                                    .title("用户消费获得分红")
                                    .description("用户消费获得分红")
                                    .operationType(PointsOperationTypeEnum.ADD.getCode())
                                    .build());



                    if (giveSuccess) {
                        // 结算成功，更新Redis数据
                        boolean settlementSuccess = dividendRedisService.settlementUserDividend(userId, pendingPoints);

                        if (settlementSuccess) {
                            totalSettledPoints = totalSettledPoints.add(pendingPoints);
                            settledCount++;

                            log.info("用户{}分红积分发放成功，发放{}积分", userId, pendingPoints);
                        } else {
                            log.error("用户{}分红积分Redis结算失败，但积分已发放", userId);
                        }
                    } else {
                        log.error("用户{}分红积分发放失败，积分：{}", userId, pendingPoints);
                    }

                } catch (Exception e) {
                    log.error("用户{}分红积分结算异常", userId, e);
                }
            }

            // 4. 更新上次结算时间
            dividendRedisService.setLastSettlementTime(System.currentTimeMillis());

            long costTime = System.currentTimeMillis() - startTime;
            String message = String.format("分红积分结算完成，耗时%dms，结算%d个用户，总发放%.2f积分",
                    costTime, settledCount, totalSettledPoints);

            log.info(message);
            return new SettlementResult(settledCount, totalSettledPoints, true, message);

        } catch (Exception e) {
            String errorMsg = "分红积分结算失败：" + e.getMessage();
            log.error(errorMsg, e);
            return new SettlementResult(0, BigDecimal.ZERO, false, errorMsg);
        }
    }


    @Override
    public BigDecimal getUserPendingDividendPoints(Long userId) {
        // 返回用户待发放分红积分
        return dividendRedisService.getUserPendingDividend(userId);
    }

    @Override
    public BigDecimal getUserTotalDividendPoints(Long userId) {
        // 返回用户已发放分红积分总量
        return dividendRedisService.getUserTotalDividend(userId);
    }

    @Override
    public DividendRedisService.DividendStatistics getDividendStatistics() {
        try {
            DividendRedisService.DividendStatistics dividendStats = dividendRedisService.getDividendStatistics();
            BigDecimal platformTotalConsumption = consumptionRedisService.getPlatformTotalConsumption();

            return new DividendRedisService.DividendStatistics(
                    dividendStats.getTotalPendingDividend().add(dividendStats.getTotalSettledDividend()), // 总分红积分
                    platformTotalConsumption,
                    dividendStats.getPendingUserCount(),
                    dividendStats.getLastSettlementTime()
            );
        } catch (Exception e) {
            log.error("获取分红统计信息失败", e);
            return new DividendRedisService.DividendStatistics(BigDecimal.ZERO, BigDecimal.ZERO, 0, 0L);
        }
    }
    /**
     * 获取用户消费占比
     */
    @Override
    public BigDecimal getUserConsumptionRatio(Long userId) {
        try {
            BigDecimal userConsumption = consumptionRedisService.getUserTotalConsumption(userId);
            BigDecimal platformConsumption = consumptionRedisService.getPlatformTotalConsumption();

            if (platformConsumption.compareTo(BigDecimal.ZERO) <= 0) {
                return BigDecimal.ZERO;
            }

            return userConsumption.divide(platformConsumption, 6, java.math.RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.error("计算用户{}消费占比失败", userId, e);
            return BigDecimal.ZERO;
        }
    }
}
