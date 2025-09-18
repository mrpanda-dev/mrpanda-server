package com.zynn.mrpanda.common.enums;

import lombok.Getter;

/**
 * 业务枚举
 */
@Getter
public enum BizEnum {
    order("order", "订单"),
    file("file", "文件"),
    pay("pay", "支付");

    final String code;
    final String intro;

    BizEnum(String code, String intro) {
        this.code = code;
        this.intro = intro;
    }
}
