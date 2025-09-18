package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账户类型枚举
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Getter
@AllArgsConstructor
public enum AccountTypeEnum {
    
    USER("USER", "普通用户"),
    MERCHANT("MERCHANT", "商家"),
    ADMIN("ADMIN", "管理员"),
    ;

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     */
    public static AccountTypeEnum getByCode(String code) {
        for (AccountTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("未知的账户类型: " + code);
    }
} 