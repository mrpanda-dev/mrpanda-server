package com.zynn.mrpanda.service.weixin.pay;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author dingpengkai
 * @date 2024-07-18
 */
@Component
@ConfigurationProperties(prefix = "weixin.pay")
@Data
@ToString
@ConditionalOnExpression(
        "#{@environment.containsProperty('weixin.pay.mch-id')}"
)
public class WechatPayProperties {

    private String appId;

    private String appSecret;

    private String mchId;

    private String mchSerialNo;

    private String apiKey;

    private String notifyUrl;

    private String keyPath;

}
