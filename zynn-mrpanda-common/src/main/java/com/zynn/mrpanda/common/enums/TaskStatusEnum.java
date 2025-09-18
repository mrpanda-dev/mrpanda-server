package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务枚举
 */
@AllArgsConstructor
@Getter
public enum TaskStatusEnum {

    RUNNING(1, "进行中"),

    ENDED(2, "结束"),


    ;

    private Integer code;
    private String desc;

    public static TaskStatusEnum getByCode(Integer code) {
        for (TaskStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}