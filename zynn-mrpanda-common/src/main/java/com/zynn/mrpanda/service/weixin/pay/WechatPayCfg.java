package com.zynn.mrpanda.service.weixin.pay;

import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * @author dingpengkai
 * @date 2024-08-13
 */
@Configuration
@ConditionalOnExpression(
        "#{@environment.containsProperty('weixin.pay.mch-id')}"
)
public class WechatPayCfg {

    @Autowired
    private WechatPayProperties wechatPayProperties;

    @Bean
    public RSAAutoCertificateConfig rsaAutoCertificateConfig() throws IOException {
        ClassPathResource keyResource = new ClassPathResource(wechatPayProperties.getKeyPath());
        InputStream inputStream = keyResource.getInputStream();
        String key = IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        return new RSAAutoCertificateConfig.Builder().merchantId(wechatPayProperties.getMchId())
//                .privateKeyFromPath(path)
                .privateKey(key).merchantSerialNumber(wechatPayProperties.getMchSerialNo()).apiV3Key(wechatPayProperties.getApiKey()).build();
    }
}
