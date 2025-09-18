package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户参与任务状态枚举
 */
@AllArgsConstructor
@Getter
public enum TaskParticipationStatusEnum {
//    UNCLAIMED(0, "未参与"),
    IN_PROGRESS(1, "进行中"),
    REWARD_CLAIMABLE(2, "待领取奖励"),
    COMPLETED(3, "已领取奖励"),
    FAILED(4, "任务失败");
    ;

    private Integer code;
    private String desc;

    public static TaskParticipationStatusEnum getByCode(Integer code) {
        for (TaskParticipationStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }


}
