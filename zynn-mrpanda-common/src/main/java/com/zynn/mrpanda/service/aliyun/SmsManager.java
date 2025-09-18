package com.zynn.mrpanda.service.aliyun;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.enums.SmsScenarioEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.common.util.PhoneNumberUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

/**
 * @author dingpengkai
 * @description: 发送
 * @date 2024-08-07
 */
@Slf4j
@Component
public class SmsManager {

    @Autowired
    private Client smsClient;


    /***
     * 国内发送短信
     * @param phoneNumber
     * @param smsTemplate
     * @param params
     */
    public void sendSms(String phoneNumber, SmsTemplate smsTemplate, Map<String, Object> params) {
        SendSmsRequest request = new SendSmsRequest();
        RuntimeOptions runtime = new RuntimeOptions();
        try {
            //关闭自动重试
            runtime.setAutoretry(false);
            request.setPhoneNumbers(phoneNumber);
            request.setSignName(smsTemplate.getSignName());
            request.setTemplateCode(smsTemplate.getTemplateCode());
            request.setTemplateParam(JacksonUtil.json(params));
            SendSmsResponse response = smsClient.sendSmsWithOptions(request, runtime);
            log.info("向 {} 发送 {} 短信完成, response:{}", phoneNumber, smsTemplate.name(), JacksonUtil.json(response));
        } catch (TeaException error) {
            throw AppException.ofInternal("发送短信失败", error.getMessage());
        } catch (Exception e) {
            throw AppException.ofInternal("发送短信失败：" + e.getMessage(), e);
        }
    }

    /**
     * 统一发送验证码短信（自动选择国内/国际通道）
     */
    public void sendVerificationCode(String phoneNumber, SmsScenarioEnum scenario, String code) {
        String normalizedPhone = PhoneNumberUtil.normalizePhoneNumber(phoneNumber);
        if (PhoneNumberUtil.isDomesticNumber(normalizedPhone)) {
            //国内
            scenario = SmsScenarioEnum.LOGIN;
            sendSmsWithTemplate(normalizedPhone, scenario, code, "Domestic");
        } else {
            //香港
            sendSmsWithTemplate(normalizedPhone, scenario, code, "International");
        }
    }

    /**
     * 统一的短信发送方法
     */
    private void sendSmsWithTemplate(String phoneNumber, SmsScenarioEnum scenario, String code, String type) {
        try {
            // 国际号码特殊处理
            if ("International".equals(type)) {
                phoneNumber = "+852" + phoneNumber;
            }else {
                phoneNumber = "+86" + phoneNumber;
            }

            SendSmsRequest request = new SendSmsRequest();
            RuntimeOptions runtime = new RuntimeOptions();

            runtime.setAutoretry(false);
            request.setPhoneNumbers(phoneNumber);
            request.setSignName(scenario.getSignName());
            request.setTemplateCode(scenario.getTemplateCode());
            request.setTemplateParam(JacksonUtil.json(Collections.singletonMap("code", code)));

            SendSmsResponse response = smsClient.sendSmsWithOptions(request, runtime);

            log.info("向{}号码 {} 发送 {} 验证码完成, response:{}",
                    type, PhoneNumberUtil.maskPhoneNumber(phoneNumber),
                    scenario.getDescription(), JacksonUtil.json(response));

        } catch (Exception e) {
            log.error("发送{}验证码短信异常: {}", type, e.getMessage(), e);
            throw AppException.ofInternal(ResponseEnum.PHONE_CAPTCHA_FAIL);
        }
    }







}
