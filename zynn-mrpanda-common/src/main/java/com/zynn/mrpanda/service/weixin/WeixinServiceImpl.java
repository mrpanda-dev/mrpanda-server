package com.zynn.mrpanda.service.weixin;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.util.GsonUtil;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.common.weixin.WxMiniApp;
import com.zynn.mrpanda.model.dto.LoginDTO;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.model.entity.UserInfo;
import com.zynn.mrpanda.model.param.user.UserUpdateParam;
import com.zynn.mrpanda.service.UserInfoService;
import com.zynn.mrpanda.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @date 2024-07-17
 */
@Slf4j
@Service
public class WeixinServiceImpl implements WeixinService {

    @Autowired
    private IConsts consts;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private UserService userService;
    @Autowired
    private UserInfoService userInfoService;

    /**
     * 微信登录
     *
     * @param code 微信小程序登录授权码
     * @return
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-login/code2Session.html}
     */
    @Override
    public LoginDTO login(String code) {
        String openId = getOpenid(code);
        User user = userService.lambdaQuery().eq(User::getWechatOpenid, openId).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            user = new User();
            user.setUid(IdUtil.fastSimpleUUID());
            user.setWechatOpenid(openId);
            user.setAddTime(LocalDateTime.now());
            userService.save(user);
            UserInfo ui = new UserInfo();
            ui.setUserId(user.getId());
            String name = "wx_" + RandomUtil.randomString(6);
            ui.setName(name);
            ui.setNickname(name);
            userInfoService.save(ui);
        }
        StpUtil.login(user.getId());
        return userService.packLoginDTO(user);
    }


    /**
     * 获取openid
     *
     * @param code 微信小程序登录授权码
     * @return
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-login/code2Session.html}
     */
    @Override
    public String getOpenid(String code) {
        Assert.notBlank(code, "微信小程序登录授权码不能为空");
        WxMiniApp wxMiniApp = consts.wxMiniApp();
        log.info("获取 [{}] 小程序openId ", wxMiniApp.getAppName());
        String url = WeixinConfig.JSCODE_2_SESSION_URL
                + "?appid=" + wxMiniApp.getAppId()
                + "&secret=" + wxMiniApp.getAppSecret()
                + "&js_code=" + code
                + "&grant_type=authorization_code";
        String result = restTemplate.getForObject(url, String.class);
        log.info("请求微信 openId,result : {}", result);
        JsonObject jsonObject = GsonUtil.getGson().fromJson(result, JsonObject.class);
        JsonElement openid = jsonObject.get("openid");
        String openId = ObjectUtils.isEmpty(openid) ? null : openid.getAsString();
        Assert.notBlank(openId, "请求微信 openId 为空 ，微信返回结果：{}", result);
        return openId;
    }

    /**
     * 获取 AccessToken
     *
     * @return
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/mp-access-token/getAccessToken.html}
     */
    @Override
    public String getAccessToken() {
        WxMiniApp wxMiniApp = consts.wxMiniApp();
        String url = WeixinConfig.ACCESS_TOKEN_URL
                + "?grant_type=client_credential"
                + "&appid=" + wxMiniApp.getAppId()
                + "&secret=" + wxMiniApp.getAppSecret();
        String result = restTemplate.getForObject(url, String.class);
        JsonNode node = JacksonUtil.parse(result);
        String accessToken = node.get("access_token").asText("");
        Assert.notBlank(accessToken, "请求微信 access_token 为空 ，微信返回结果：{}", result);
        return accessToken;
    }

    /**
     * 授权手机号
     *
     * @param code 微信小程序获取手机号授权码
     * @return
     * @link {https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-info/phone-number/getPhoneNumber.html}
     */
    @Override
    public String allowPhone(String code) {
        Assert.notBlank(code, "微信小程序获取手机号授权码不能为空");
        String accessToken = getAccessToken();
        String url = WeixinConfig.USER_PHONE_URL
                + "?access_token=" + accessToken;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":\"" + code + "\"}";
//        Map<String, Object> m = Maps.newHashMap();
//        m.put("code", code);
//        HttpEntity<String> request = new HttpEntity<>(JacksonUtil.json(m), headers);
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        String result = restTemplate.postForObject(url, request, String.class);
        log.info("请求微信手机号返回结果,result : {}", result);
        JsonNode node = JacksonUtil.parse(result);
        if (node.get("errcode").asInt() != 0) {
            throw AppException.ofInternal("请求微信手机号失败 ，微信返回结果：{}", result);
        }
        String phoneNumber = node.get("phone_info").get("phoneNumber").asText("");
        Assert.notBlank(phoneNumber, "请求用户手机号失败 ，微信返回结果：{}", result);
        Long userId = StpUtil.getLoginIdAsLong();
        userService.updateUser(UserUpdateParam.builder().phone(phoneNumber).id(userId).build());
        log.info("更新用户【{}】手机号成功 .", userId);
        return phoneNumber;
    }

}
