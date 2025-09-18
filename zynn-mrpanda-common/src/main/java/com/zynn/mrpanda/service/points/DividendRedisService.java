package com.zynn.mrpanda.service.points;

import com.zynn.mrpanda.common.consts.RedisConsts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 用户分红积分计算
 */
@Slf4j
@Component
public class DividendRedisService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    // 上次结算时间
    private static final String LAST_SETTLEMENT_KEY = RedisConsts.DividendEnum.LAST_SETTLEMENT_KEY.getKey();
    // 用户已发放分红积分总量
    private static final String USER_TOTAL_DIVIDEND_KEY = RedisConsts.DividendEnum.USER_TOTAL_DIVIDEND_KEY.getKey();
    // 用户待发放分红积分
    private static final String USER_PENDING_DIVIDEND_KEY = RedisConsts.DividendEnum.USER_PENDING_DIVIDEND_KEY.getKey();


    /**
     * 计算并暂存分红积分
     * @param userId 用户ID
     * @param userConsumption 用户当前总消费
     * @param platformConsumption 平台当前总消费
     * @param orderDividendPoints 订单分红积分总量
     * @return 处理结果
     */
    public OrderDividendResult calculateAndStoreDividend(Long userId, BigDecimal userConsumption,
                                                         BigDecimal platformConsumption, BigDecimal orderDividendPoints) {
        try {
            // 参数校验
            if (platformConsumption.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("平台总消费为0，无法计算分红占比");
                return OrderDividendResult.failure("平台总消费为0");
            }

            BigDecimal thisDividendPoints = userConsumption
                    .divide(platformConsumption, 15, RoundingMode.HALF_UP)
                    .multiply(orderDividendPoints)
                    .setScale(10, RoundingMode.HALF_UP);

            // 暂存分红积分
            String userPendingDividendKey = USER_PENDING_DIVIDEND_KEY + userId;
            BigDecimal pendingTotal = new BigDecimal(stringRedisTemplate.opsForValue()
                    .increment(userPendingDividendKey, thisDividendPoints.doubleValue()).toString())
                    .setScale(10, RoundingMode.HALF_UP);

            log.info("用户{}分红积分计算完成：消费{}元，本次分红{}积分，待发放{}积分",
                    userId, userConsumption,
                    thisDividendPoints, pendingTotal);

            return OrderDividendResult.success(userConsumption, platformConsumption, thisDividendPoints, pendingTotal);

        } catch (Exception e) {
            log.error("计算用户{}分红积分失败，消费：{}，平台总消费：{}，积分：{}",
                    userId, userConsumption, platformConsumption, orderDividendPoints, e);
            return OrderDividendResult.failure("计算异常");
        }
    }


    /**
     * 实时计算并加入用户自己的分红积分
     */
    public OrderDividendResult calculateDividend(Long userId, BigDecimal userConsumption,
                                                         BigDecimal platformConsumption, BigDecimal orderDividendPoints) {
        try {
            // 参数校验
            if (platformConsumption.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("平台总消费为0，无法计算分红占比");
                return OrderDividendResult.failure("平台总消费为0");
            }

            BigDecimal thisDividendPoints = userConsumption
                    .divide(platformConsumption, 15, RoundingMode.HALF_UP)
                    .multiply(orderDividendPoints)
                    .setScale(10, RoundingMode.HALF_UP);

            return OrderDividendResult.success(userConsumption, platformConsumption, thisDividendPoints, null);

        } catch (Exception e) {
            log.error("计算用户{}分红积分失败，消费：{}，平台总消费：{}，积分：{}",
                    userId, userConsumption, platformConsumption, orderDividendPoints, e);
            return OrderDividendResult.failure("计算异常");
        }
    }






    /**
     * 获取所有有待发放分红积分的用户
     */
    public Set<Long> getAllPendingDividendUserIds() {
        try {
            String pattern = USER_PENDING_DIVIDEND_KEY + "*";
            Set<String> keys = stringRedisTemplate.keys(pattern);

            if (keys == null || keys.isEmpty()) {
                return new HashSet<>();
            }

            Set<Long> userIds = new HashSet<>();
            for (String key : keys) {
                try {
                    String userIdStr = key.replace(USER_PENDING_DIVIDEND_KEY, "");
                    Long userId = Long.valueOf(userIdStr);

                    // 检查是否有待发放积分
                    String pendingPoints = stringRedisTemplate.opsForValue().get(key);
                    if (pendingPoints != null && new BigDecimal(pendingPoints).compareTo(BigDecimal.ZERO) > 0) {
                        userIds.add(userId);
                    }
                } catch (Exception e) {
                    log.warn("解析待发放分红用户ID失败，key: {}", key);
                }
            }

            return userIds;
        } catch (Exception e) {
            log.error("获取所有待发放分红用户ID失败", e);
            return new HashSet<>();
        }
    }


    /**
     * 获取用户待发放分红积分
     */
    public BigDecimal getUserPendingDividend(Long userId) {
        try {
            String key = USER_PENDING_DIVIDEND_KEY + userId;
            String value = stringRedisTemplate.opsForValue().get(key);
            return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取用户{}待发放分红积分失败", userId, e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 批量获取用户待发放分红积分
     */
    public Map<Long, BigDecimal> batchGetUserPendingDividends(Set<Long> userIds) {
        try {
            if (userIds == null || userIds.isEmpty()) {
                return new HashMap<>();
            }

            List<String> keys = new ArrayList<>();
            for (Long userId : userIds) {
                keys.add(USER_PENDING_DIVIDEND_KEY + userId);
            }

            List<String> values = stringRedisTemplate.opsForValue().multiGet(keys);
            Map<Long, BigDecimal> result = new HashMap<>();

            int index = 0;
            for (Long userId : userIds) {
                String value = values.get(index);
                BigDecimal pendingPoints = value != null ? new BigDecimal(value) : BigDecimal.ZERO;
                if (pendingPoints.compareTo(BigDecimal.ZERO) > 0) {
                    result.put(userId, pendingPoints);
                }
                index++;
            }

            return result;
        } catch (Exception e) {
            log.error("批量获取用户待发放分红积分失败", e);
            return new HashMap<>();
        }
    }

    /**
     * 结算用户分红积分（清空待发放，累加到已发放总量）
     */
    public boolean settlementUserDividend(Long userId, BigDecimal pendingPoints) {
        try {
            String pendingKey = USER_PENDING_DIVIDEND_KEY + userId;
            String totalKey = USER_TOTAL_DIVIDEND_KEY + userId;

            // 清空待发放积分
            stringRedisTemplate.delete(pendingKey);

            // 累加到已发放总量
            stringRedisTemplate.opsForValue().increment(totalKey, pendingPoints.doubleValue());

            log.debug("用户{}分红积分结算完成，发放{}积分", userId, pendingPoints);
            return true;
        } catch (Exception e) {
            log.error("结算用户{}分红积分失败", userId, e);
            return false;
        }
    }


    /**
     * 获取用户已发放分红积分总量
     */
    public BigDecimal getUserTotalDividend(Long userId) {
        try {
            String key = USER_TOTAL_DIVIDEND_KEY + userId;
            String value = stringRedisTemplate.opsForValue().get(key);
            return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取用户{}已发放分红积分总量失败", userId, e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 设置上次结算时间
     */
    public void setLastSettlementTime(long timestamp) {
        try {
            stringRedisTemplate.opsForValue().set(LAST_SETTLEMENT_KEY, String.valueOf(timestamp));
        } catch (Exception e) {
            log.error("设置上次结算时间失败", e);
        }
    }



    /**
     * 获取上次结算时间
     */
    public long getLastSettlementTime() {
        try {
            String value = stringRedisTemplate.opsForValue().get(LAST_SETTLEMENT_KEY);
            return value != null ? Long.parseLong(value) : 0L;
        } catch (Exception e) {
            log.error("获取上次结算时间失败", e);
            return 0L;
        }
    }
    /**
     * 获取分红统计信息
     */
    public DividendStatistics getDividendStatistics() {
        try {
            // 计算待发放分红积分总量
            BigDecimal totalPendingDividend = BigDecimal.ZERO;
            Set<Long> pendingUserIds = getAllPendingDividendUserIds();
            for (Long userId : pendingUserIds) {
                totalPendingDividend = totalPendingDividend.add(getUserPendingDividend(userId));
            }

            // 计算已发放分红积分总量
            BigDecimal totalSettledDividend = BigDecimal.ZERO;
            String pattern = USER_TOTAL_DIVIDEND_KEY + "*";
            Set<String> totalKeys = stringRedisTemplate.keys(pattern);
            if (totalKeys != null && !totalKeys.isEmpty()) {
                List<String> values = stringRedisTemplate.opsForValue().multiGet(totalKeys);
                for (String value : values) {
                    if (value != null) {
                        totalSettledDividend = totalSettledDividend.add(new BigDecimal(value));
                    }
                }
            }

            long lastSettlementTime = getLastSettlementTime();

            return new DividendStatistics(
                    totalPendingDividend,
                    totalSettledDividend,
                    pendingUserIds.size(),
                    lastSettlementTime
            );
        } catch (Exception e) {
            log.error("获取分红统计信息失败", e);
            return new DividendStatistics(BigDecimal.ZERO, BigDecimal.ZERO, 0, 0L);
        }
    }



    /**
     * 订单分红处理结果类
     */
    public static class OrderDividendResult {
        private boolean success;
        private String message;
        private BigDecimal userConsumption;
        private BigDecimal platformConsumption;
        private BigDecimal thisDividendPoints;
        private BigDecimal pendingTotal;

        private OrderDividendResult(boolean success, String message, BigDecimal userConsumption,
                                    BigDecimal platformConsumption, BigDecimal thisDividendPoints, BigDecimal pendingTotal) {
            this.success = success;
            this.message = message;
            this.userConsumption = userConsumption;
            this.platformConsumption = platformConsumption;
            this.thisDividendPoints = thisDividendPoints;
            this.pendingTotal = pendingTotal;
        }

        public static OrderDividendResult success(BigDecimal userConsumption, BigDecimal platformConsumption,
                                                  BigDecimal thisDividendPoints, BigDecimal pendingTotal) {
            return new OrderDividendResult(true, "计算成功", userConsumption, platformConsumption, thisDividendPoints, pendingTotal);
        }

        public static OrderDividendResult failure(String message) {
            return new OrderDividendResult(false, message, null, null, null, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BigDecimal getUserConsumption() { return userConsumption; }
        public BigDecimal getPlatformConsumption() { return platformConsumption; }
        public BigDecimal getThisDividendPoints() { return thisDividendPoints; }
        public BigDecimal getPendingTotal() { return pendingTotal; }
    }

    /**
     * 分红统计信息类
     */
    public static class DividendStatistics {
        private BigDecimal totalPendingDividend;
        private BigDecimal totalSettledDividend;
        private int pendingUserCount;
        private long lastSettlementTime;

        public DividendStatistics(BigDecimal totalPendingDividend, BigDecimal totalSettledDividend,
                                  int pendingUserCount, long lastSettlementTime) {
            this.totalPendingDividend = totalPendingDividend;
            this.totalSettledDividend = totalSettledDividend;
            this.pendingUserCount = pendingUserCount;
            this.lastSettlementTime = lastSettlementTime;
        }

        // Getters
        public BigDecimal getTotalPendingDividend() { return totalPendingDividend; }
        public BigDecimal getTotalSettledDividend() { return totalSettledDividend; }
        public int getPendingUserCount() { return pendingUserCount; }
        public long getLastSettlementTime() { return lastSettlementTime; }
    }

}
