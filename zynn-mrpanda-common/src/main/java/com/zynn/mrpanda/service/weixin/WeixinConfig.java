package com.zynn.mrpanda.service.weixin;

import org.springframework.context.annotation.Configuration;

/**
 * @author dingpengkai
 * @description: 微信配置
 * @version 1.0
 * @date 2024-07-18
 */
@Configuration
public class WeixinConfig {

    /**
     * 获取小程序用户openid
     */
    public static final String JSCODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 获取接口调用凭据 (AccessToken)
     */
    public static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    /**
     * 获取手机号
     */
    public static final String USER_PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";

}
