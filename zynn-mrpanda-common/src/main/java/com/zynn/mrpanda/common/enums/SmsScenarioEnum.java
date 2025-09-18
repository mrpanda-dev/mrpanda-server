package com.zynn.mrpanda.common.enums;

import lombok.Getter;
import java.util.Locale;
/**
 * @author caibq
 * @date 2025/8/18
 * @description: 手机号发送验证码
 */
@Getter
public enum SmsScenarioEnum {

    /**
     * 注册验证码   国际
     */
    REGISTER("注册验证码", "", ""),

    /**
     * 密码重置验证码  国际
     */
    RESET_PASSWORD("密码重置验证码", "", ""),

    /**
     * 登录验证码
     */
    LOGIN("登录验证码", "", "");

    private final String description;
    private final String templateCode;
    private final String signName;

    SmsScenarioEnum(String description, String templateCode, String signName) {
        this.description = description;
        this.templateCode = templateCode;
        this.signName = signName;
    }
}
