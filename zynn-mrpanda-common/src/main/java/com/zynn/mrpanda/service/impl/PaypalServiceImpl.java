package com.zynn.mrpanda.service.impl;

import cn.hutool.core.lang.Assert;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.model.dto.paypal.PaypalToken;
import com.zynn.mrpanda.model.param.paypal.CreateOrderParam;
import com.zynn.mrpanda.service.PaypalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

/**
 * @author dingpengkai
 * @date 2024-07-17
 */
@Slf4j
@Service
public class PaypalServiceImpl implements PaypalService {

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public String createOrder(CreateOrderParam param) {
        PaypalToken paypalToken = getToken();
        Assert.notNull(paypalToken, "获取paypal token失败");
        log.info("获取paypal access_token: {}", paypalToken.getAccessToken());

        String url = baseUrl + "/v2/checkout/orders";

        // 创建 HttpHeaders 实例
        HttpHeaders headers = new HttpHeaders();

        // 设置 Authorization header，使用 Bearer token
        headers.add("Authorization", "Bearer " + paypalToken.getAccessToken());

        HttpEntity<CreateOrderParam> entity = new HttpEntity<>(param, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        return response.getBody();
    }


    /**
     * 获取paypal token
     * @return
     */
    private PaypalToken getToken() {
        String url = baseUrl + "/v1/oauth2/token";
        // 创建 HttpHeaders 实例
        HttpHeaders headers = new HttpHeaders();

        // 将用户名和密码转换为 Base64 编码的字符串
        String authHeader = "Basic " + new String(Base64.getEncoder().encode((clientId + ":" + secretKey).getBytes()));

        // 将 Authorization header 添加到 HttpHeaders 中
        headers.add("Authorization", authHeader);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        // Create the request entity
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        // 创建 HttpEntity，将 HttpHeaders 作为参数传入
        ResponseEntity<PaypalToken> response = restTemplate.exchange(url, HttpMethod.POST, request, PaypalToken.class);
        log.info("获取paypal接口响应body: {}", JacksonUtil.json(response.getBody()));
        return response.getBody();
    }

}
