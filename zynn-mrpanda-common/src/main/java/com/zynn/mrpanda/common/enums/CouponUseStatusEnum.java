package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券使用状态枚举
 */
@Getter
@AllArgsConstructor
public enum CouponUseStatusEnum {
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
     * 根据状态码获取枚举
     * @param code 状态码
     * @return 枚举对象
     */
    public static CouponUseStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CouponUseStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
