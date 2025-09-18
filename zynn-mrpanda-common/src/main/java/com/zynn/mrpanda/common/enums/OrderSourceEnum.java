package com.zynn.mrpanda.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 订单来源
 * @author:  dingpengkai
 * @date:  2024/8/12 13:49
 */
@AllArgsConstructor
@Getter
public enum OrderSourceEnum {

    PC("PC","PC端"),
    APP("APP","APP端"),
    WAP("WAP","WAP端"),
    WECHAT_MINI("WECHAT_MINI","微信小程序"),
    ;
    private String code;
    private String desc;
    public static OrderSourceEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrderSourceEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    
}
