package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author dingpengkai
 * @description: 排序参数
 * @date 2024-06-21
 */
@Data
public class SortItem {
    /**
     * 需要进行排序的字段
     */
    private String column;
    /**
     * 是否正序排列，默认 true
     */
    private boolean asc = true;



}
