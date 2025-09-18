package com.zynn.mrpanda.service.stripe;

import com.stripe.StripeClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author dingpengkai
 * @date 2024-09-03
 */
@ConditionalOnExpression(
        "#{@environment.containsProperty('stripe.secret-key')}"
)
@Configuration
public class StripeCfg {

    @Autowired
    private StripeProperties stripeProperties;

    @Bean
    public StripeClient stripeClient() {
        return new StripeClient(stripeProperties.getSecretKey());
    }

}
