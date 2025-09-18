package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.LoginDTO;
import com.zynn.mrpanda.service.weixin.WeixinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 微信通用接口
 *
 * @author dingpengkai
 * @date 2024-07-29
 */
@RestController
@RequestMapping("/weixin")
public class WeixinController {

    @Autowired
    private WeixinService weixinService;

    /**
     * 微信小程序登录
     *
     * @param code 微信小程序登录授权码
     * @return
     */
    @SaIgnore
    @PostMapping("/login")
    public R<LoginDTO> login(String code) {
        return R.ok(weixinService.login(code));
    }

    /**
     * 授权手机号
     *
     * @param code 微信小程序获取手机号授权码
     * @return
     */
    @PostMapping("/allow-phone")
    public R<String> allowPhone(String code) {
        return R.ok(weixinService.allowPhone(code));
    }


}
