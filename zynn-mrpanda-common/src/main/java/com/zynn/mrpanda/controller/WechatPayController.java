package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import com.wechat.pay.java.service.refund.model.Refund;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.service.weixin.pay.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author dingpengkai
 * @date 2024-07-17
 */
@RestController
@RequestMapping("/wechat-pay")
@ConditionalOnExpression(
        "#{@environment.containsProperty('weixin.pay.mch-id')}"
)
public class WechatPayController {

    @Autowired
    private WechatPayService wechatPayService;
    @Autowired
    private JsapiService jsapiService;
    @Autowired
    private NativeService nativeService;

    /**
     * 微信小程序支付
     *
     * @param param
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/mini-prepay.html}
     */
    @PostMapping("/jsapi/create-order")
    public R<PrepayWithRequestPaymentResponse> jsapiCreateOrder(@Validated @RequestBody CreateJsapiOrderParam param) {
        return R.ok(jsapiService.createOrder(param));
    }

    /**
     * 微信扫码支付
     *
     * @param orderNo 订单号
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/native-payment/native-transfer-payment.html}
     */
    @PostMapping("/native/create-order")
    public R<PrepayResponse> nativeCreateOrder(String orderNo) {
        return R.ok(nativeService.createOrder(orderNo));
    }

    /**
     * 微信支付回调
     *
     * @param request
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/payment-notice.html}
     */
    @SaIgnore
    @PostMapping("/pay-notify")
    public String payNotify(HttpServletRequest request) {
        try {
            wechatPayService.payNotify(request);
            return StrUtil.EMPTY;
        } catch (Exception e) {
            Map<String, String> map = MapUtil.of("code", "FAIL");
            map.put("message", e.getMessage());
            return JacksonUtil.json(map);
        }
    }

    /**
     * 微信查询订单
     *
     * @param orderNo 订单号
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/query-by-out-trade-no.html}
     */
    @GetMapping("/order-info")
    public R<Transaction> orderInfo(String orderNo) {
        Transaction orderInfo = wechatPayService.orderInfo(orderNo);
        if (orderInfo == null) {
            throw AppException.ofInternal("获取微信订单信息异常");
        }
        return R.ok(orderInfo);
    }

    /**
     * 微信关闭订单
     *
     * @param orderNo 订单号
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/close-order.html}
     */
    @PostMapping("/close-order")
    public R<Void> closeOrder(String orderNo) {
        return R.ok(wechatPayService.closeOrder(orderNo));
    }

    /**
     * 微信退款申请
     *
     * @param param
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/create.html}
     */
    @PostMapping("/refunds")
    public String refunds(@Validated @RequestBody RefundsParam param) {
        return wechatPayService.refunds(param);
    }

    /**
     * 微信退款回调
     *
     * @param request
     * @return
     */
    @SaIgnore
    @PostMapping("/refund-notify")
    public String refundNotify(HttpServletRequest request) {
        try {
            wechatPayService.refundNotify(request);
            return StrUtil.EMPTY;
        } catch (Exception e) {
            Map<String, String> map = MapUtil.of("code", "FAIL");
            map.put("message", e.getMessage());
            return JacksonUtil.json(map);
        }
    }

    /**
     * 微信查询订单退款信息
     *
     * @param orderNo 订单号
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/query-by-out-refund-no.html}
     */
    @GetMapping("/refund-info")
    public R<Refund> refundInfo(String orderNo) {
        return R.ok(wechatPayService.refundInfo(orderNo));
    }


}
