package com.zynn.mrpanda.common.enums;

/**
 * 积分记录类型枚举
 */

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 积分记录类型枚举
 */
@Getter
@AllArgsConstructor
public enum PointsRecordTypeEnum {

    USER_TASK_EARN(1, "用户任务获得"),
    USER_CONSUME(2, "用户消费扣除"),
    MERCHANT_PURCHASE(3, "商家购买"),
    MERCHANT_CONSUME(4, "商家消费扣除"),
    SYSTEM_REWARD(5, "系统赠送"),
    DIVIDEND(6, "分红"),
    //活动获得
    ACTIVITY_GAME_EARN(7, "活动获得"),
    //商家任务扣除
    MERCHANT_TASK_DEDUCT(8, "商家任务扣除"),
    ;

    private final Integer code;
    private final String desc;

    public static PointsRecordTypeEnum getByCode(Integer code) {
        for (PointsRecordTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}