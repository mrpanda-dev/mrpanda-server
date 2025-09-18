package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 订单状态
 * @author: caibq
 * @date:
 */
@AllArgsConstructor
@Getter
public enum OrderStatusEnum {
    /**
     * 待支付
     */
    WAITPAY("WAITPAY", "待支付"),

    /**
     * 手动取消
     */
    CANCEL("CANCEL", "手动取消"),

    /**
     * 已支付
     */
    COMPLETED("COMPLETED", "已支付"),

    /**
     * 超时未支付自动取消
     */
    CANCELLED("CANCELLED", "超时未支付自动取消"),

    /**
     * 已退款
     */
    REFUND("REFUND", "已退款");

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
    public static OrderStatusEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrderStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }


}
