package com.zynn.mrpanda.model.param;

import lombok.Data;

import java.util.List;

/**
 * @author dingpengkai
 * @date 2024-06-21
 */
@Data
public class SortParam {
    /**
     * 排序集合
     */
    private List<SortItem> sortItems;
}
