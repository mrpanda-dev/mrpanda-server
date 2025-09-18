package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商家类型枚举
 */
@AllArgsConstructor
@Getter
public enum MerchantTypeEnum {
    FOOD("FOOD", "美食"),      // 美食类商家
    ENTERTAINMENT("ENTERTAINMENT", "娱乐"),  // 娱乐类商家
    TRAVEL("TRAVEL", "出行"),    // 出行类商家
    LIFESTYLE("LIFESTYLE", "生活");  // 生活类商家

    private String code;
    private String desc;

    public static MerchantTypeEnum getByCode(String code) {
        for (MerchantTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
