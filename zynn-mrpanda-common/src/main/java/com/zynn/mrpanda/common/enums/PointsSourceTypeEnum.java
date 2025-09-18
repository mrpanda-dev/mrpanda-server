package com.zynn.mrpanda.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 积分来源类型枚举
 */
@Getter
@AllArgsConstructor
public enum PointsSourceTypeEnum {

    TASK("TASK", "任务"),
    PURCHASE("PURCHASE", "购买"),
    CONSUME("CONSUME", "消费"),
    REWARD("REWARD", "奖励"),
    REFUND("REFUND", "退款"),
    SYSTEM("SYSTEM", "系统"),
    ACTIVITY("ACTIVITY", "活动"),
    SIGN_IN("SIGN_IN", "签到"),
    INVITE("INVITE", "邀请"),
    DIVIDEND("DIVIDEND", "分红"),
    GAME("GAME", "游戏"),
    ;

    private final String code;
    private final String desc;

    public static PointsSourceTypeEnum getByCode(String code) {
        for (PointsSourceTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}