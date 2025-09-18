package com.zynn.mrpanda.service.aliyun;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum SmsTemplate {
    /**
     * 验证码
     */
    VERIFY_CODE("","");

    /**
     * 模板code
     */
    private String templateCode;
    /**
     * 签名名称
     */
    private String signName;

}
