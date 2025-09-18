package com.zynn.mrpanda.service.alipay;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author dingpengkai
 * @date 2024-08-13
 */
@Component
@ConfigurationProperties(prefix = "alipay")
@Data
@ToString
public class AlipayProperties {
    private String appId;
    private String privateKey;
    private String publicKey;
    private String signType;
    private String charset;
    private String gatewayUrl;
    private String notifyUrl;
    private String alipayPublicKey;
}
