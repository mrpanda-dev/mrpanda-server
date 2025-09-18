package com.zynn.mrpanda.service.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * @author dingpengkai
 * @date 2024-08-19
 */
@Slf4j
public abstract class BaseSchedule {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    protected void wrapRun(String taskKey, String taskName, Long timeout, TimeUnit timeUnit, Runnable task) {
        if (Boolean.TRUE.equals(stringRedisTemplate.opsForValue().setIfAbsent(taskKey, "lock", timeout, timeUnit))) {
            try {
                log.info("【定时任务 - {}】开始执行 ...", taskName);
                task.run();
                log.info("【定时任务 - {}】执行完成 .", taskName);
            } finally {
                stringRedisTemplate.delete(taskKey);
                log.info("【定时任务 - {}】释放锁 {} .", taskName, taskKey);
            }
        } else {
            log.info("【定时任务 - {}】已经运行或被其他节点锁定 .", taskName);
        }
    }

    public abstract void run();

}
