package com.zynn.mrpanda.service.task;

import com.zynn.mrpanda.common.consts.RedisConsts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 任务Redis工具类
 */
@Slf4j
@Component
public class TaskRedisService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final String TASK_PARTICIPANTS_COUNT_KEY = RedisConsts.TaskEnum.TASK_PARTICIPANTS_COUNT_KEY.getKey();
    private static final String TASK_PARTICIPANTS_MAX_KEY = RedisConsts.TaskEnum.TASK_PARTICIPANTS_MAX_KEY.getKey();
    private static final String TASK_PARTICIPANTS_USERS_KEY = RedisConsts.TaskEnum.TASK_PARTICIPANTS_USERS_KEY.getKey();

    /**
     * 原子性参与任务的Lua脚本
     * 1. 检查用户是否已参与
     * 2. 检查参与人数是否已满
     * 3. 原子性增加参与人数并添加用户
     */
    private static final String PARTICIPATE_TASK_LUA_SCRIPT =
            "local taskId = KEYS[1]\n" +
                    "local userId = ARGV[1]\n" +
                    "local countKey = 'zynn-mrpanda:task:participants:count:' .. taskId\n" +
                    "local maxKey = 'zynn-mrpanda:task:participants:max:' .. taskId\n" +
                    "local usersKey = 'zynn-mrpanda:task:participants:users:' .. taskId\n" +
                    "\n" +
                    "-- 检查任务是否存在（通过maxKey是否存在）\n" +
                    "if redis.call('EXISTS', maxKey) == 0 then\n" +
                    "    return {-3, '任务不存在或已过期'}\n" +
                    "end\n" +
                    "\n" +
                    "-- 检查用户是否已参与\n" +
                    "if redis.call('SISMEMBER', usersKey, userId) == 1 then\n" +
                    "    return {-1, '您已参与该任务'}\n" +
                    "end\n" +
                    "\n" +
                    "-- 获取当前参与人数和上限\n" +
                    "local currentCount = tonumber(redis.call('GET', countKey) or '0')\n" +
                    "local maxCount = tonumber(redis.call('GET', maxKey))\n" +
                    "\n" +
                    "-- 检查是否已满\n" +
                    "if currentCount >= maxCount then\n" +
                    "    return {-2, '参与人数已满'}\n" +
                    "end\n" +
                    "\n" +
                    "-- 原子性操作：增加计数并添加用户\n" +
                    "local newCount = redis.call('INCR', countKey)\n" +
                    "redis.call('SADD', usersKey, userId)\n" +
                    "\n" +
                    "-- 返回成功结果和当前参与人数\n" +
                    "return {1, newCount}";

    /**
     * 初始化任务参与数据到Redis
     * @param taskId 任务ID
     * @param maxParticipants 最大参与人数
     * @param endTime 任务结束时间
     */
    public void initTaskParticipationData(Long taskId, Integer maxParticipants, LocalDateTime endTime) {
        try {
            String countKey = TASK_PARTICIPANTS_COUNT_KEY + taskId;
            String maxKey = TASK_PARTICIPANTS_MAX_KEY + taskId;
            String usersKey = TASK_PARTICIPANTS_USERS_KEY + taskId;

            // 设置参与人数为0
            stringRedisTemplate.opsForValue().set(countKey, "0");

            // 设置最大参与人数
            stringRedisTemplate.opsForValue().set(maxKey, String.valueOf(maxParticipants));

            // 初始化用户集合（空集合）
            // Redis Set在没有元素时自动不存在，所以这里不需要特别操作

            // 计算过期时间（任务结束时间 + 1天缓冲时间）
            Duration duration = Duration.between(LocalDateTime.now(), endTime.plusDays(1));
            long expireSeconds = Math.max(duration.getSeconds(), 3600); // 最少1小时

            // 设置过期时间
            stringRedisTemplate.expire(countKey, expireSeconds, TimeUnit.SECONDS);
            stringRedisTemplate.expire(maxKey, expireSeconds, TimeUnit.SECONDS);
            stringRedisTemplate.expire(usersKey, expireSeconds, TimeUnit.SECONDS);

            log.info("任务{}的Redis参与数据初始化成功，最大参与人数：{}，过期时间：{}秒",
                    taskId, maxParticipants, expireSeconds);
        } catch (Exception e) {
            log.error("初始化任务{}的Redis参与数据失败", taskId, e);
            throw new RuntimeException("初始化任务参与数据失败");
        }
    }
    /**
     * 原子性参与任务
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return ParticipationResult 参与结果
     */
    public ParticipationResult participateTaskAtomically(Long taskId, Long userId) {
        try {
            RedisScript<Object> script = new DefaultRedisScript<>(PARTICIPATE_TASK_LUA_SCRIPT, Object.class);
            Object result = stringRedisTemplate.execute(script,
                    Arrays.asList(String.valueOf(taskId)),
                    String.valueOf(userId));

            if (result instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                java.util.List<Object> list = (java.util.List<Object>) result;
                Long code = Long.valueOf(list.get(0).toString());
                String message = list.get(1).toString();

                if (code == 1) {
                    // 参与成功
                    Long currentCount = Long.valueOf(message);
                    log.info("用户{}成功参与任务{}，当前参与人数：{}", userId, taskId, currentCount);
                    return ParticipationResult.success(currentCount);
                } else {
                    // 参与失败
                    log.warn("用户{}参与任务{}失败：{}", userId, taskId, message);
                    return ParticipationResult.failure(code, message);
                }
            } else {
                log.error("Redis脚本执行返回异常结果：{}", result);
                return ParticipationResult.failure(-999L, "系统异常");
            }
        } catch (Exception e) {
            log.error("用户{}参与任务{}时Redis操作异常", userId, taskId, e);
            return ParticipationResult.failure(-999L, "系统异常");
        }
    }
    /**
     * 获取当前参与人数
     * @param taskId 任务ID
     * @return 当前参与人数
     */
    public Integer getCurrentParticipants(Long taskId) {
        try {
            String countKey = TASK_PARTICIPANTS_COUNT_KEY + taskId;
            String count = stringRedisTemplate.opsForValue().get(countKey);
            return count != null ? Integer.valueOf(count) : 0;
        } catch (Exception e) {
            log.error("获取任务{}当前参与人数失败", taskId, e);
            return 0;
        }
    }

    /**
     * 检查用户是否已参与任务
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 是否已参与
     */
    public Boolean isUserParticipated(Long taskId, Long userId) {
        try {
            String usersKey = TASK_PARTICIPANTS_USERS_KEY + taskId;
            return stringRedisTemplate.opsForSet().isMember(usersKey, String.valueOf(userId));
        } catch (Exception e) {
            log.error("检查用户{}是否参与任务{}失败", userId, taskId, e);
            return false;
        }
    }


    /**
     * 清理任务的Redis数据
     * @param taskId 任务ID
     */
    public void cleanTaskData(Long taskId) {
        try {
            String countKey = TASK_PARTICIPANTS_COUNT_KEY + taskId;
            String maxKey = TASK_PARTICIPANTS_MAX_KEY + taskId;
            String usersKey = TASK_PARTICIPANTS_USERS_KEY + taskId;

            stringRedisTemplate.delete(Arrays.asList(countKey, maxKey, usersKey));
            log.info("任务{}的Redis数据清理完成", taskId);
        } catch (Exception e) {
            log.error("清理任务{}的Redis数据失败", taskId, e);
        }
    }

    /**
     * 参与结果类
     */
    public static class ParticipationResult {
        private boolean success;
        private Long code;
        private String message;
        private Long currentCount;

        private ParticipationResult(boolean success, Long code, String message, Long currentCount) {
            this.success = success;
            this.code = code;
            this.message = message;
            this.currentCount = currentCount;
        }

        public static ParticipationResult success(Long currentCount) {
            return new ParticipationResult(true, 1L, "参与成功", currentCount);
        }

        public static ParticipationResult failure(Long code, String message) {
            return new ParticipationResult(false, code, message, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public Long getCode() { return code; }
        public String getMessage() { return message; }
        public Long getCurrentCount() { return currentCount; }
    }




}
