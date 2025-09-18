package com.zynn.mrpanda.common.util;

import com.fasterxml.jackson.core.type.TypeReference;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 通用缓存工具类
 */
@Component
@Slf4j
public class CacheUtil {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 通用缓存查询方法
     *
     * @param cacheKey 缓存key
     * @param clazz 返回类型
     * @param dbQuery 数据库查询方法
     * @param expireHours 过期时间（小时），默认24小时
     * @return 查询结果
     */
    public <T> T getCachedData(String cacheKey, Class<T> clazz, Supplier<T> dbQuery, long expireHours) {
        // 查缓存
        String cachedJson = stringRedisTemplate.opsForValue().get(cacheKey);
        if (StrUtil.isNotBlank(cachedJson)) {
            try {
                T result = JSONUtil.toBean(cachedJson, clazz);
                log.debug("缓存命中，key：{}", cacheKey);
                return result;
            } catch (Exception e) {
                log.warn("解析缓存数据失败，删除缓存，key：{}", cacheKey, e);
                stringRedisTemplate.delete(cacheKey);
            }
        }

        // 查数据库并缓存
        T data = dbQuery.get();
        if (data != null) {
            try {
                stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(data), expireHours, TimeUnit.HOURS);
                log.debug("数据已缓存，key：{}，过期时间：{}小时", cacheKey, expireHours);
            } catch (Exception e) {
                log.error("缓存数据失败，key：{}", cacheKey, e);
            }
        }

        return data;
    }


    /**
     * 针对List类型的缓存查询方法
     */
    public <T> List<T> getCachedList(String cacheKey, Class<T> elementClass, Supplier<List<T>> dbQuery, long expireHours) {
        // 查缓存
        String cachedJson = stringRedisTemplate.opsForValue().get(cacheKey);
        if (StrUtil.isNotBlank(cachedJson)) {
            try {
                List<T> result = JSONUtil.toList(cachedJson, elementClass);
                log.debug("缓存命中，key：{}", cacheKey);
                return result;
            } catch (Exception e) {
                log.warn("解析缓存数据失败，删除缓存，key：{}", cacheKey, e);
                stringRedisTemplate.delete(cacheKey);
            }
        }

        // 查数据库并缓存
        List<T> data = dbQuery.get();
        if (data != null) {
            try {
                stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(data), expireHours, TimeUnit.HOURS);
                log.debug("数据已缓存，key：{}，过期时间：{}小时", cacheKey, expireHours);
            } catch (Exception e) {
                log.error("缓存数据失败，key：{}", cacheKey, e);
            }
        }

        return data;
    }

    /**
     * 通用缓存查询方法 - 默认24小时过期
     */
    public <T> T getCachedData(String cacheKey, Class<T> clazz, Supplier<T> dbQuery) {
        return getCachedData(cacheKey, clazz, dbQuery, 24);
    }

    /**
     * 更新缓存
     */
    public <T> void updateCache(String cacheKey, T data, long expireHours) {
        if (data != null) {
            stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(data), expireHours, TimeUnit.HOURS);
            log.debug("更新缓存，key：{}", cacheKey);
        }
    }

    /**
     * 更新缓存 - 默认24小时过期
     */
    public <T> void updateCache(String cacheKey, T data) {
        updateCache(cacheKey, data, 24);
    }

    /**
     * 删除缓存
     */
    public void deleteCache(String cacheKey) {
        stringRedisTemplate.delete(cacheKey);
        log.debug("删除缓存，key：{}", cacheKey);
    }

    /**
     * 刷新缓存（重新查询数据库并更新缓存）
     */
    public <T> T refreshCache(String cacheKey, Class<T> clazz, Supplier<T> dbQuery, long expireHours) {
        // 先删除旧缓存
        stringRedisTemplate.delete(cacheKey);

        // 重新查询并缓存
        return getCachedData(cacheKey, clazz, dbQuery, expireHours);
    }

    /**
     * 刷新缓存 - 默认24小时过期
     */
    public <T> T refreshCache(String cacheKey, Class<T> clazz, Supplier<T> dbQuery) {
        return refreshCache(cacheKey, clazz, dbQuery, 24);
    }

}
