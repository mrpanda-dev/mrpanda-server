package com.zynn.mrpanda.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
@Data
@AllArgsConstructor
public class DictionaryOptionVO {
    /**
     * 选项键值
     */
    private String key;

    /**
     * 选项显示文本
     */
    private String value;

    /**
     * 排序序号
     */
    private Integer sortOrder;

}
