package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author caibq
 * @date 2025/7/24
 * @description:
 */
@Getter
@AllArgsConstructor
public enum OrderVerificationStatusEnum {

    /**
     * 未核销
     */
    UNVERIFIED("UNVERIFIED", "未核销"),


    /**
     * 已核销
     */
    VERIFIED("VERIFIED", "已核销");

    private final String code;
    private final String desc;


    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     */
    public static OrderVerificationStatusEnum fromCode(String code) {
        for (OrderVerificationStatusEnum status : OrderVerificationStatusEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
