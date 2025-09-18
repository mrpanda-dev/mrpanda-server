package com.zynn.mrpanda.common.config;

import com.twitter.clientlib.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
@Configuration
public class TwitterConfig {

    @Value("${twitter.api.bearerToken}")
    private String bearerToken;

    @Bean
    public ApiClient twitterApiClient() {
        ApiClient apiClient = new ApiClient();
        apiClient.setBearerToken(bearerToken);
        return apiClient;
    }
}