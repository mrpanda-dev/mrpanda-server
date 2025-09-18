package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.common.util.SendMessageUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * @author caibq
 * @date 2025/8/19
 * @description:
 */
public class SendPhoneCaptchaTest extends BaseTest {

    @Resource
    private SendMessageUtil sendMessageUtil;

    @Test
    public void testSendPhoneCaptcha() {
        String phone = "61517525";
        String type = "1";
        String captcha = sendMessageUtil.sendPhoneCaptcha(phone, Integer.parseInt(type));
        System.out.println(captcha);
    }
}
