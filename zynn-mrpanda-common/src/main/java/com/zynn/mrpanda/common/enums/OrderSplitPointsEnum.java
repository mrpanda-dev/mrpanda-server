package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单积分枚举
 */
@Getter
@AllArgsConstructor
public enum OrderSplitPointsEnum {
    /**
     * 待分账
     */
    WAIT("WAIT", "待分"),

    /**
     * 分账成功
     */
    SUCCESS("SUCCESS", "分成功"),

    /**
     * 分账失败
     */
    FAIL("FAIL", "分失败"),

    /**
     * 不用分
     */
    NOT_NEED("NOT_NEED", "不用分"),
    ;


    /**
     * 操作码
     */
    private final String code;

    /**
     * 操作描述
     */
    private final String desc;

    /**
     * 根据操作码获取枚举
     * @param code 操作码
     * @return 枚举对象
     */
    public static OrderSplitPointsEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrderSplitPointsEnum operation : values()) {
            if (operation.getCode().equals(code)) {
                return operation;
            }
        }
        return null;
    }


}
