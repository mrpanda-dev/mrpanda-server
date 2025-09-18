package com.zynn.mrpanda.common.util;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
public class ConvertUtils {
    /**
     * 字符串列表转Long列表
     *
     * @param stringList 字符串列表
     * @return Long列表
     */
    public static List<Long> stringListToLongList(List<String> stringList) {
        if (stringList == null || stringList.isEmpty()) {
            return new ArrayList<>();
        }

        return stringList.stream()
                .filter(StrUtil::isNotBlank)
                .map(str -> Convert.toLong(str, null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

}
