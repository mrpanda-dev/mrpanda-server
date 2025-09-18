package com.zynn.mrpanda.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

/**
 * @author dingpengkai
 * @version 1.0
 * @description: 分页结果集
 * @date 2024-05-29x
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {

    private long total;
    private Collection<T> records;

    public static <T> PageResult<T> of(long total, Collection<T> records) {
        return new PageResult<>(total, records);
    }
}
