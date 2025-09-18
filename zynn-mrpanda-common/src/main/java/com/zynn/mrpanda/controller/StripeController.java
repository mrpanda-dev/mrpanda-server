package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.service.stripe.StripeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @description: stripe 支付
 * @author: dingpengkai
 * @date: 2024/9/3 14:52
 */
@ConditionalOnExpression(
        "#{@environment.containsProperty('stripe.secret-key')}"
)
@RestController
@RequestMapping("/stripe")
public class StripeController {

    @Autowired
    private StripeService stripeService;

    /**
     * 创建下单意向
     *
     * @param orderNo 订单号
     * @return
     */
    @PostMapping(value = "/create-payment-intent")
    public R<String> createPaymentIntent(@Validated String orderNo) {
        return R.ok(stripeService.createPaymentIntent(orderNo));
    }

    /**
     * 查询支付订单
     *
     * @param paymentIntentId stripe支付订单id
     * @return
     */
    @GetMapping("/retrieve-payment-intent")
    public R<String> retrievePaymentIntent(@Validated String paymentIntentId) {
        return R.ok(stripeService.retrievePaymentIntent(paymentIntentId));
    }

    /**
     * 回调事件
     *
     * @param payload
     * @param sigHeader
     * @return
     */
    @SaIgnore
    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("Stripe-Signature") String sigHeader) {
        try {
            stripeService.webhook(payload, sigHeader);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(400).build();
        }

    }


}
