package com.zynn.mrpanda.common.util;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.RandomUtil;
import com.google.common.collect.Lists;
import com.zynn.mrpanda.common.enums.SmsScenarioEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.config.MailManager;
import com.zynn.mrpanda.service.aliyun.SmsManager;
import com.zynn.mrpanda.service.aliyun.SmsTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Component
public class SendMessageUtil {

    @Autowired
    private MailManager mailManager;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private SmsManager smsManager;
    public String sendEmailCaptcha(String email, int type) {
        Assert.notBlank(email, "邮箱不能为空");
        String captcha = RandomUtil.randomInt(100001, 999999) + "";
        String redisKey;
        String message;
        switch (type) {
            case 1:
                //邮箱注册验证码
                mailManager.sendHtml(Lists.newArrayList(email), "【MR.PANDA!】郵箱註冊 ",
                        "<html>" +
                                "<body>" +
                                "<p><span style=\"line-height:1.5\">【MR.PANDA!】郵箱註冊    驗證碼（10分鐘內有效）：<strong><span style=\"font-size:18px;color:#f60a0a\">" +
                                captcha + "</span></strong>，請勿洩露於他人！</span></p>" +
                                "</body>" +
                                "</html>");
                redisKey = RedisConsts.UserEnum.email_register_captcha.getKey() + email;
                message = "【邮箱注册】 验证码发送成功！";
                break;
            case 2:
                String content = "<html>" +
                        "<body>" +
                        "<p><span style=\"line-height:1.5\">【MR.PANDA!】郵箱密碼重置     驗證碼（10分鐘內有效）：<strong><span style=\"font-size:18px;color:#f60a0a\">" +
                        captcha + "</span></strong>，請勿洩露於他人！</span></p>" +
                        "</body>" +
                        "</html>";
                mailManager.sendHtml(Collections.singletonList(email), "【MR.PANDA!】郵箱密碼重置", content);
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + email;
                message = "【密码重置】邮箱验证码发送成功！";
                break;
            default:
                throw AppException.ofInternal("parameter error");
        }
        stringRedisTemplate.opsForValue().set(redisKey, captcha, 10, TimeUnit.MINUTES);
        return message;
    }
    public String sendPhoneCaptcha(String phone, int type) {
        Assert.notBlank(phone, "手机号不能为空");
        //手机号验证码
        String captcha = RandomUtil.randomInt(100001, 999999) + "";
        String message;
        String redisKey;
        SmsScenarioEnum scenario;
        switch (type) {
            case 1:
                redisKey =
                        RedisConsts.UserEnum.phone_register_captcha.getKey() + phone;
                message = "【用户注册】手机验证码发送成功（十分钟内有效）！";
                scenario = SmsScenarioEnum.REGISTER;
                break;
            case 2:
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + phone;
                message = "【密码重置】手机验证码发送成功（十分钟内有效）！";
                scenario = SmsScenarioEnum.RESET_PASSWORD;
                break;
            default:
                throw AppException.ofInternal("parameter error");
        }
        stringRedisTemplate.opsForValue().set(redisKey, captcha, 10, TimeUnit.MINUTES);

        // 使用新的统一发送方法
        smsManager.sendVerificationCode(phone, scenario, captcha);
//        smsManager.sendSms(phone, SmsTemplate.VERIFY_CODE, Collections.singletonMap("code", captcha));
        return message;
    }










}
