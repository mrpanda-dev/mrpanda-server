package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 分账状态枚举
 */
@Getter
@AllArgsConstructor
public enum SplitStatusEnum {
    /**
     * 待分账
     */
    WAIT("WAIT", "待分账"),

    /**
     * 分账成功
     */
    SUCCESS("SUCCESS", "分账成功"),

    /**
     * 分账失败
     */
    FAIL("FAIL", "分账失败");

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
    public static SplitStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (SplitStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

}
