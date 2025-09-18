package com.zynn.mrpanda.service.weixin.pay;

import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author dingpengkai
 * @description: jsapi 支付
 * @date 2024-08-12
 */
@Slf4j
@Service
@ConditionalOnExpression(
        "#{@environment.containsProperty('weixin.pay.mch-id')}"
)
public class JsapiService extends WechatPayService {

    @Autowired
    private WechatPayProperties wechatPayProperties;
    @Autowired
    private OrderService orderService;
    @Autowired
    private RSAAutoCertificateConfig rsaAutoCertificateConfig;
    @Autowired
    private IConsts consts;

    /**
     * 创建小程序支付订单
     *
     * @param req
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/mini-prepay.html}
     */
    public PrepayWithRequestPaymentResponse createOrder(CreateJsapiOrderParam req) {
//        Order order = orderService.checkOrder(req.getOrderNo());
        // 构建service
        JsapiServiceExtension service =
                new JsapiServiceExtension.Builder().config(rsaAutoCertificateConfig).build();
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
//        amount.setTotal(order.getPaymentAmount().multiply(new BigDecimal(100)).intValue());
        request.setAmount(amount);
        //【附加数据】 附加数据，在查询API和支付通知中原样返回，可作为自定义参数使用，实际情况下只有支付完成状态才会返回该字段。
//        request.setAttach();
        request.setDescription(consts.project().getDesc());
        request.setOutTradeNo(req.getOrderNo());
        request.setAppid(wechatPayProperties.getAppId());
        request.setMchid(wechatPayProperties.getMchId());
        request.setNotifyUrl(wechatPayProperties.getNotifyUrl());
        Payer payer = new Payer();
        payer.setOpenid(req.getOpenId());
        request.setPayer(payer);
        // 调用下单方法，得到应答
        return service.prepayWithRequestPayment(request);
    }

}
