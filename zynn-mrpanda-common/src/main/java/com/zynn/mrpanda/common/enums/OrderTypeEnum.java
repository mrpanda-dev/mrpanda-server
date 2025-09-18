package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 订单类型枚举
 * @author:  dingpengkai
 * @date:  2024/8/16 17:55
 */
@Getter
@AllArgsConstructor
public enum OrderTypeEnum {

    NORMAL("NORMAL", "普通订单"),
    MALL("MALL", "商城订单");

    private final String code;
    private final String description;

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     * @param code 订单类型编码
     * @return OrderTypeEnum
     */
    public static OrderTypeEnum fromCode(String code) {
        for (OrderTypeEnum type : OrderTypeEnum.values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
