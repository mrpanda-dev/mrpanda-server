package com.zynn.mrpanda.service.comsumption;

import com.zynn.mrpanda.common.consts.RedisConsts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 消费统计redis
 */
@Slf4j
@Component
public class ConsumptionRedisService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    private static final String PLATFORM_CONSUMPTION_KEY = RedisConsts.ConsumptionEnum.PLATFORM_CONSUMPTION_KEY.getKey();
    private static final String USER_CONSUMPTION_KEY_PREFIX = RedisConsts.ConsumptionEnum.USER_CONSUMPTION_KEY.getKey();
    private static final String SYNC_FLAG_KEY = RedisConsts.ConsumptionEnum.SYNC_FLAG_KEY.getKey();


    /**
     * 原子性增加消费金额的Lua脚本
     * 同时更新平台总消费和用户消费
     */
    private static final String ADD_CONSUMPTION_LUA_SCRIPT =
            "local platformKey = KEYS[1]\n" +
                    "local userKey = KEYS[2]\n" +
                    "local amount = ARGV[1]\n" +
                    "\n" +
                    "-- 增加平台总消费\n" +
                    "local platformTotal = redis.call('INCRBYFLOAT', platformKey, amount)\n" +
                    "\n" +
                    "-- 增加用户消费\n" +
                    "local userTotal = redis.call('INCRBYFLOAT', userKey, amount)\n" +
                    "\n" +
                    "-- 返回结果\n" +
                    "return {platformTotal, userTotal}";


    /**
     * 原子性增加消费金额
     * @param userId 用户ID
     * @param amount 消费金额
     * @return ConsumptionResult 统计结果
     */
    public ConsumptionResult addConsumption(Long userId, BigDecimal amount) {
        try {
            String platformKey = PLATFORM_CONSUMPTION_KEY;
            String userKey = USER_CONSUMPTION_KEY_PREFIX + userId;

            RedisScript<Object> script = new DefaultRedisScript<>(ADD_CONSUMPTION_LUA_SCRIPT, Object.class);
            Object result = stringRedisTemplate.execute(script,
                    Arrays.asList(platformKey, userKey),
                    amount.toString());

            if (result instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                java.util.List<Object> list = (java.util.List<Object>) result;
                BigDecimal platformTotal = new BigDecimal(list.get(0).toString());
                BigDecimal userTotal = new BigDecimal(list.get(1).toString());

                log.info("用户{}消费{}元成功，用户总消费：{}，平台总消费：{}",
                        userId, amount, userTotal, platformTotal);
                return ConsumptionResult.success(platformTotal, userTotal);
            } else {
                log.error("Redis消费统计脚本执行返回异常结果：{}", result);
                return ConsumptionResult.failure("统计异常");
            }
        } catch (Exception e) {
            log.error("用户{}消费{}元统计失败", userId, amount, e);
            return ConsumptionResult.failure("统计失败");
        }
    }

    /**
     * 获取平台总消费
     */
    public BigDecimal getPlatformTotalConsumption() {
        try {
            String value = stringRedisTemplate.opsForValue().get(PLATFORM_CONSUMPTION_KEY);
            return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取平台总消费失败", e);
            return BigDecimal.ZERO;
        }
    }
    /**
     * 获取用户总消费
     */
    public BigDecimal getUserTotalConsumption(Long userId) {
        try {
            String userKey = USER_CONSUMPTION_KEY_PREFIX + userId;
            String value = stringRedisTemplate.opsForValue().get(userKey);
            return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取用户{}总消费失败", userId, e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取所有用户消费数据（用于同步）
     */
    public Map<Long, BigDecimal> getAllUserConsumptions() {
        try {
            String pattern = USER_CONSUMPTION_KEY_PREFIX + "*";
            Set<String> keys = stringRedisTemplate.keys(pattern);

            if (keys == null || keys.isEmpty()) {
                return new HashMap<>();
            }

            Map<Long, BigDecimal> userConsumptions = new HashMap<>();
            List<String> values = stringRedisTemplate.opsForValue().multiGet(keys);

            int index = 0;
            for (String key : keys) {
                try {
                    String userIdStr = key.replace(USER_CONSUMPTION_KEY_PREFIX, "");
                    Long userId = Long.valueOf(userIdStr);
                    BigDecimal amount = values.get(index) != null ?
                            new BigDecimal(values.get(index)) : BigDecimal.ZERO;
                    userConsumptions.put(userId, amount);
                } catch (Exception e) {
                    log.warn("解析用户消费数据失败，key: {}", key, e);
                }
                index++;
            }

            return userConsumptions;
        } catch (Exception e) {
            log.error("获取所有用户消费数据失败", e);
            return new HashMap<>();
        }
    }
    /**
     * 设置同步标识（防止重复同步）
     */
    public boolean setSyncFlag(int expireMinutes) {
        try {
            Boolean success = stringRedisTemplate.opsForValue()
                    .setIfAbsent(SYNC_FLAG_KEY, "syncing", expireMinutes, TimeUnit.MINUTES);
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            log.error("设置同步标识失败", e);
            return false;
        }
    }

    /**
     * 清除同步标识
     */
    public void clearSyncFlag() {
        try {
            stringRedisTemplate.delete(SYNC_FLAG_KEY);
        } catch (Exception e) {
            log.error("清除同步标识失败", e);
        }
    }
    /**
     * 消费统计结果类
     */
    public static class ConsumptionResult {
        private boolean success;
        private String message;
        private BigDecimal platformTotal;
        private BigDecimal userTotal;

        private ConsumptionResult(boolean success, String message, BigDecimal platformTotal, BigDecimal userTotal) {
            this.success = success;
            this.message = message;
            this.platformTotal = platformTotal;
            this.userTotal = userTotal;
        }

        public static ConsumptionResult success(BigDecimal platformTotal, BigDecimal userTotal) {
            return new ConsumptionResult(true, "统计成功", platformTotal, userTotal);
        }

        public static ConsumptionResult failure(String message) {
            return new ConsumptionResult(false, message, null, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public BigDecimal getPlatformTotal() { return platformTotal; }
        public BigDecimal getUserTotal() { return userTotal; }
    }
}

