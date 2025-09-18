package com.zynn.mrpanda.model.param.paypal;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author: dingpengkai
 * @date: 2024/7/17 11:16
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderParam {

    @JsonProperty("intent")
    private String intent;

    @JsonProperty("purchase_units")
    private PurchaseUnit[] purchaseUnits;

    @JsonProperty("payment_source")
    private PaymentSource paymentSource;

    @Data
    public static class PurchaseUnit {

        @JsonProperty("reference_id")
        private String referenceId;

        @JsonProperty("amount")
        private Amount amount;

    }

    @Data
    public static class Amount {

        @JsonProperty("currency_code")
        private String currencyCode;

        @JsonProperty("value")
        private String value;

    }

    @Data
    public static class PaymentSource {

        @JsonProperty("paypal")
        private Paypal paypal;

    }

    @Data
    public static class Paypal {

        @JsonProperty("experience_context")
        private ExperienceContext experienceContext;

    }

    @Data
    public static class ExperienceContext {

        @JsonProperty("payment_method_preference")
        private String paymentMethodPreference;

        @JsonProperty("brand_name")
        private String brandName;

        @JsonProperty("locale")
        private String locale;

        @JsonProperty("landing_page")
        private String landingPage;

        @JsonProperty("user_action")
        private String userAction;

        @JsonProperty("return_url")
        private String returnUrl;

        @JsonProperty("cancel_url")
        private String cancelUrl;
    }
}
