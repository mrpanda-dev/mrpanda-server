package com.zynn.mrpanda.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Data
@Component
@ConfigurationProperties(prefix = "rongcloud")
public class RongYunProperties {

    private String appKey;
    private String appSecret;
    private String masterUrl;
    private String spareUrl;

}
