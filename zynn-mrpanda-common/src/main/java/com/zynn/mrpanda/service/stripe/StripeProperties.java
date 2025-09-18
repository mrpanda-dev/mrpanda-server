package com.zynn.mrpanda.service.stripe;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author dingpengkai
 * @date 2024-09-03
 */
@Component
@ConfigurationProperties(prefix = "stripe")
@Data
@ToString
public class StripeProperties {

    private String secretKey;

    private String account;
    
    private String webhookSignSecret;


}
