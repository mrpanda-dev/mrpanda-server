package com.zynn.mrpanda.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务发布来源枚举
 */
@AllArgsConstructor
@Getter
public enum TaskPublishSourceEnum {
    SYSTEM("SYSTEM", "系统发布"),
    MERCHANT("MERCHANT", "商家发布");

    private final String code;

    private final String desc;
    public TaskPublishSourceEnum getByCode(String code) {
            for (TaskPublishSourceEnum value : values()) {
                if (value.code.equals(code)) {
                    return value;
                }
            }
            return null;
    }

}
