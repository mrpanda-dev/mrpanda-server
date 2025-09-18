package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
/**
 * 任务类型枚举
 */
@AllArgsConstructor
@Getter
public enum TaskTypeEnum {
    CONSUMPTION("CONSUMPTION", "支付消费", false),   // 需要积分
    NFC("NFC", "NFC打卡", false),
    SHARE("SHARE", "分享", false),
    ;              // 暂时不需要积分，但预留配置

    private final String code;
    private final String desc;
    // 判断是否需要积分
    @Getter
    private final boolean needPoints;  // 是否需要积分奖励

    public static TaskTypeEnum getByCode(String code) {
        for (TaskTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}
