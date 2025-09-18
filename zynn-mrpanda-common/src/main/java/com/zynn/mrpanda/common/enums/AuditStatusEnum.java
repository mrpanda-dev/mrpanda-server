package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审核的统一枚举
 */
@AllArgsConstructor
@Getter
public enum AuditStatusEnum {
    /**
     * 审核中
     */
    AUDITING(0, "审核中"),

    /**
     * 审核通过
     */
    AUDIT_SUCCESS(1, "审核通过"),
    /**
     * 审核失败
     */
    AUDIT_FAILED(-1, "审核失败"),

    /**
     * 待审核
     */
    WAIT_AUDIT(2, "待审核"),
    ;

    private Integer code;
    private String desc;

    public static AuditStatusEnum getByCode(Integer code) {
        for (AuditStatusEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
