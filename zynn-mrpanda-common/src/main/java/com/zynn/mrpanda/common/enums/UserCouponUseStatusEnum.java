package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户优惠券使用状态枚举
 */
@Getter
@AllArgsConstructor
public enum UserCouponUseStatusEnum {

    /**
     * 未使用
     */
    UNUSED("UNUSED", "未使用"),

    /**
     * 已使用
     */
    USED("USED", "已使用"),

    /**
     * 已过期
     */
    EXPIRED("EXPIRED", "已过期");

    /**
     * 状态码
     */
    private final String code;

    /**
     * 状态描述
     */
    private final String desc;

    /**
     * 根据code获取枚举
     */
    public static UserCouponUseStatusEnum getByCode(String code) {
        for (UserCouponUseStatusEnum statusEnum : values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum;
            }
        }
        return null;
    }
}
