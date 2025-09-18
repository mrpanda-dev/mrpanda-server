package com.zynn.mrpanda.common.lock;


import cn.hutool.core.util.StrUtil;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.util.SpElUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * @author caibq
 * @date 2025/6/16
 * @description: 分布式切面
 */
@Slf4j
@Aspect
@Order(0) //确保在事务外执行
@Component
public class RedissonLockAspect {

    @Autowired
    private LockService lockService;


    @Around("@annotation(com.zynn.mrpanda.common.lock.RedissonLock)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        RedissonLock redissonLock = method.getAnnotation(RedissonLock.class);
        String prefix = StrUtil.isBlank(redissonLock.prefixKey()) ? SpElUtils.getMethodKey(method) : redissonLock.prefixKey();//默认方法限定名+注解排名（可能多个）
        String key = SpElUtils.parseSpEl(method, joinPoint.getArgs(), redissonLock.key());
        // 添加项目级别的锁前缀
        String finalKey = RedisConsts.lockPrefix() + prefix + ":" + key;
        return lockService.executeWithLockThrows(finalKey, redissonLock.waitTime(), redissonLock.unit(), joinPoint::proceed);
    }


}
