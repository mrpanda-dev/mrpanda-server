package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付方式
 */
@Getter
@AllArgsConstructor
public enum PaymentChannelEnum {
    WECHATPAY("WECHATPAY","微信支付"),
    ALIPAY("ALIPAY","支付宝"),
    STRIPE("STRIPE","Stripe"),
    POINT("POINT","积分支付")
    ;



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
    public static PaymentChannelEnum fromCode(String code) {
        for (PaymentChannelEnum status : PaymentChannelEnum.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
