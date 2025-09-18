package com.zynn.mrpanda.common.enums;

import lombok.Getter;
import lombok.AllArgsConstructor;

/**
 * 用户优惠券获取方式枚举
 */
@Getter
@AllArgsConstructor
public enum UserCouponGetTypeEnum {

    /**
     * 系统发放
     */
    SYSTEM("SYSTEM", "系统发放"),

    /**
     * 积分兑换
     */
    EXCHANGE("EXCHANGE", "积分兑换"),

    /**
     * 活动获得
     */
    ACTIVITY("ACTIVITY", "活动获得");

    /**
     * 类型码
     */
    private final String code;

    /**
     * 类型描述
     */
    private final String desc;

    /**
     * 根据code获取枚举
     */
    public static UserCouponGetTypeEnum getByCode(String code) {
        for (UserCouponGetTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }
}
