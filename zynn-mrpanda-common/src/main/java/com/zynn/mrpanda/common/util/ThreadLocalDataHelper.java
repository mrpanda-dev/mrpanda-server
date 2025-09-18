package com.zynn.mrpanda.common.util;

import cn.hutool.core.map.MapUtil;

import java.util.Map;

/**
 * 请求参数传递辅助类
 */
public class ThreadLocalDataHelper {
    /**
     * 请求参数存取
     */
    private static final ThreadLocal<Map<String, Object>> REQUEST_DATA = new ThreadLocal<>();

    /**
     * 设置数据 Map
     *
     * @param dataMap 请求参数 MAP 对象
     */
    public static void setDataMap(Map<String, Object> dataMap) {
        REQUEST_DATA.set(dataMap);
    }

    /**
     * 获取  Map 中指定key的数据
     *
     * @param key 数据 key
     */
    public static <T> T getData(String key) {
        Map<String, Object> dataMap = getDataMap();
        if (MapUtil.isNotEmpty(dataMap)) {
            return (T) dataMap.get(key);
        }
        return null;
    }

    /**
     * 获取 Map
     *
     * @return 请求参数 MAP 对象
     */
    public static Map<String, Object> getDataMap() {
        return REQUEST_DATA.get();
    }

    /**
     * 清理数据 Map
     */
    public static void clear() {
        REQUEST_DATA.remove();
    }

    /**
     * 清理指定数据
     *
     * @param key 数据 key
     */
    public static void clear(String key) {
        Map<String, Object> dataMap = getDataMap();
        if (MapUtil.isNotEmpty(dataMap)) {
            dataMap.remove(key);
        }
    }
}
