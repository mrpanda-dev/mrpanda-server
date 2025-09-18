package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author caibq
 * @date 2025/6/23
 * @description:
 */
@Getter
@AllArgsConstructor
public enum PointsOperationTypeEnum {
    /**
     * 增加积分
     */
    ADD("ADD", "增加积分"),

    /**
     * 减少积分
     */
    DEDUCT("DEDUCT", "减少积分"),

    /**
     * 减少积分-冻结
     */
    DEDUCT_FREEZE("DEDUCT_FREEZE", "减少积分-冻结"),

    /**
     * 冻结积分（可用积分转为冻结积分）
     */
    FREEZE("FREEZE", "冻结积分"),

    /**
     * 解冻积分（冻结积分转为可用积分）
     */
    UNFREEZE("UNFREEZE", "解冻积分");

    private final String code;
    private final String desc;

    /**
     * 根据code获取枚举
     */
    public static PointsOperationTypeEnum getByCode(String code) {
        for (PointsOperationTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的积分操作类型: " + code);
    }
}
