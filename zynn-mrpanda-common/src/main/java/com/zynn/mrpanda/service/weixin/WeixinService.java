package com.zynn.mrpanda.service.weixin;


import com.zynn.mrpanda.model.dto.LoginDTO;

/**
 * @author:  dingpengkai
 * @date:  2024/7/17 11:22
 */
public interface WeixinService {
    /**
     * 微信小程序登录
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-login/code2Session.html}
     * @param code 微信小程序登录授权码
     * @return
     */
    LoginDTO login(String code);

    /**
     * 获取openid
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-login/code2Session.html}
     * @param code 微信小程序登录授权码
     * @return
     */
    String getOpenid(String code);

    /**
     * 获取 AccessToken
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/mp-access-token/getAccessToken.html}
     * @return
     */
    String getAccessToken();

    /**
     * 授权手机号
     *
     * @param code 微信小程序获取手机号授权码
     * @return
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-info/phone-number/getPhoneNumber.html}
     */
    String allowPhone(String code);


}
