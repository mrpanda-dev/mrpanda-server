package com.zynn.mrpanda.model.dto.paypal;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author dingpengkai
 * @date 2024-07-17
 */
@Data
public class PaypalToken {
    @JsonProperty("scope")
    private String scope;

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("token_type")
    private String tokenType;

    @JsonProperty("app_id")
    private String appId;

    @JsonProperty("expires_in")
    private int expiresIn;

    @JsonProperty("nonce")
    private String nonce;
}
