package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author caibq
 * @date 2025/8/4
 * @description: 任务分类枚举  后续开放
 */
@AllArgsConstructor
@Getter
public enum TaskCategoryEnum {
    PUBLIC("PUBLIC", "公共任务"),
    CITY("CITY", "城市任务"),
    NODE("NODE", "节点任务");

    private final String code;
    private final String desc;

    public static TaskCategoryEnum getByCode(String  code) {
        for (TaskCategoryEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
