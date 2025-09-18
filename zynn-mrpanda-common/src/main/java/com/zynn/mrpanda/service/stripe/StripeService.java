package com.zynn.mrpanda.service.stripe;

import com.google.gson.JsonSyntaxException;
import com.stripe.StripeClient;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.enums.PaymentChannelEnum;
import com.zynn.mrpanda.common.util.GsonUtil;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author dingpengkai
 * @description: Stripe 支付服务类
 * @date 2024-09-03
 */
@Slf4j
@Service
@ConditionalOnExpression(
        "#{@environment.containsProperty('stripe.secret-key')}"
)
public class StripeService {

    @Autowired
    private StripeClient stripeClient;
    @Autowired
    private OrderService orderService;
    @Autowired
    private StripeProperties stripeProperties;

    /**
     * 创建下单意向
     *
     * @param orderNo
     * @return
     */
    public String createPaymentIntent(String orderNo) {
//        Order order = orderService.checkOrder(orderNo);
        try {
            PaymentIntentCreateParams params =
                    PaymentIntentCreateParams.builder()
                            //todo-dpk 注意：这里不同币种有不同的换算 ，参考：https://docs.stripe.com/api/payment_intents/create
//                            .setAmount(order.getPaymentAmount().multiply(new BigDecimal(100)).longValue())
//                            .setCurrency(order.getCurrency().toLowerCase())
                            .setAutomaticPaymentMethods(
                                    PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                            .setEnabled(true)
                                            .build()
                            )
                            .putMetadata("orderNo", orderNo)
                            .build();

            PaymentIntent pi = stripeClient.paymentIntents().create(params);
            return GsonUtil.json(pi);
        } catch (StripeException e) {
            throw AppException.ofInternal("stripe 下单异常:" + e.getMessage(), e);
        }
    }

    /**
     * 查询支付订单信息
     *
     * @param paymentIntentId stripe支付订单id
     * @return
     * @throws StripeException
     */
    public String retrievePaymentIntent(String paymentIntentId) {
        try {
            return GsonUtil.json(stripeClient.paymentIntents().retrieve(paymentIntentId));
        } catch (StripeException e) {
            throw AppException.ofInternal("查询stripe支付订单信息异常", e);
        }
    }

    /**
     * 监听事件
     *
     * @param payload
     * @param sigHeader
     * @throws Exception
     */
    public void webhook(String payload, String sigHeader) throws Exception {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeProperties.getWebhookSignSecret());
        } catch (JsonSyntaxException e) {
            log.error("Error parsing payload: " + e.getMessage(), e);
            throw e;
        } catch (SignatureVerificationException e) {
            log.error("Error verifying webhook signature: " + e.getMessage(), e);
            throw e;
        }

        // Deserialize the nested object inside the event
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject;
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        } else {
            // Deserialization failed, probably due to an API version mismatch.
            // Refer to the Javadoc documentation on `EventDataObjectDeserializer` for
            // instructions on how to handle this case, or return an error here.
            log.error("deserialize StripeObject error");
            throw AppException.ofInternal("deserialize StripeObject error");
        }

        // Handle the event
        switch (event.getType()) {
            case "payment_intent.succeeded":
                //处理支付成功事件
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
                log.info("PaymentIntent was successful! ,paymentIntent:{}", JacksonUtil.json(paymentIntent));
//                orderService.completeOrder(paymentIntent.getMetadata().get("orderNo"), paymentIntent.getId(),
//                        PaymentChannelEnum.STRIPE);
                break;
            default:
                log.info("Unhandled event type: {}", event.getType());
        }
    }
}
