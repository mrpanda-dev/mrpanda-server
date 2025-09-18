package com.zynn.mrpanda.service.weixin.pay;

import cn.hutool.core.lang.Assert;
import cn.hutool.extra.servlet.ServletUtil;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.http.Constant;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.*;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.enums.PaymentChannelEnum;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * @author dingpengkai
 * @description: 微信支付通用方法
 * @date 2024-07-17
 */
@Slf4j
@Service
@ConditionalOnExpression(
        "#{@environment.containsProperty('weixin.pay.mch-id')}"
)
public class WechatPayService {

    @Autowired
    private WechatPayProperties wechatPayProperties;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private OrderService orderService;
    @Autowired
    private RSAAutoCertificateConfig rsaAutoCertificateConfig;
    @Autowired
    private IConsts consts;

    /**
     * 订单查询
     *
     * @param orderNo
     * @return
     */
    public Transaction orderInfo(String orderNo) {
        Assert.notBlank(orderNo, "订单号不能为空");
        try {
            JsapiServiceExtension service =
                    new JsapiServiceExtension.Builder().config(rsaAutoCertificateConfig).build();
            QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
            request.setMchid(wechatPayProperties.getMchId());
            request.setOutTradeNo(orderNo);
            return service.queryOrderByOutTradeNo(request);
        } catch (Exception e) {
            log.error("查询微信订单失败", e);
            return null;
        }
    }

    /**
     * 小程序微信支付回调
     *
     * @param request
     */
    public void payNotify(HttpServletRequest request) {
        // 初始化 NotificationParser
        NotificationParser parser = new NotificationParser(rsaAutoCertificateConfig);
        //验签并解密支付结果
        Transaction parse = parser.parse(buildNotifyRequestParam(request), Transaction.class);
        completeOrder(parse, 1);
    }

    /**
     * 完成订单
     *
     * @param transaction 订单支付结果
     * @param type        1：微信支付回调，2：微信订单查询
     */
    public void completeOrder(Transaction transaction, int type) {
        String prefix = (type == 1 ? "【微信支付回调】" : "【微信订单查询】");
        Assert.notNull(transaction, "微信订单支付结果数据不能为空");
        log.info("{} 解析到订单支付结果数据：{}", prefix, JacksonUtil.json(transaction));
        if (Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())) {
            log.info("{} 支付成功处理订单 {} ...", prefix, transaction.getOutTradeNo());
//            orderService.completeOrder(transaction.getOutTradeNo(), transaction.getTransactionId(),
//                    PaymentChannelEnum.WECHATPAY);
        } else {
            log.info("{} 解析到订单 {} 未支付成功，当前状态 {} ", prefix, transaction.getOutTradeNo(), transaction.getTradeState());
        }
    }

    /**
     * 退款申请
     *
     * @param param
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/create.html}
     */
    @Transactional(rollbackFor = Exception.class)
    public String refunds(RefundsParam param) {
        synchronized (this) {
            Order order = orderService.lambdaQuery().eq(Order::getOrderNo, param.getOrderNo()).oneOpt().orElse(null);
            Assert.notNull(order, "订单[{}]不存在！", param.getOrderNo());
            // 构建退款service
            RefundService service = new RefundService.Builder().config(rsaAutoCertificateConfig).build();
            //构建退款请求
            CreateRequest request = new CreateRequest();
            //构建订单金额信息
            AmountReq amountReq = new AmountReq();
            //退款金额
            amountReq.setRefund(order.getPaymentAmount().multiply(new BigDecimal(100)).longValue());
            //原订单金额
            amountReq.setTotal(order.getPaymentAmount().multiply(new BigDecimal(100)).longValue());
            //货币类型(默认人民币)
            amountReq.setCurrency("CNY");
            request.setAmount(amountReq);
            request.setOutTradeNo(order.getOrderNo());
            request.setReason("退款");
            //商户退款单号
            request.setOutRefundNo(order.getOrderNo());
            //退款通知回调地址，可设可不设，我是没有设置的
            //如果要设置就在配置加上对应的参数和参数值即可
            // request.setNotifyUrl(wechatPayProperties.getRefundNotify());

            // 调用微信sdk退款接口
            Refund refund = service.create(request);
            log.info("请求退款返回：{}", JacksonUtil.json(refund));
            //todo-dpk 逻辑处理
            switch (refund.getStatus()) {
                case SUCCESS:
                    return "退款成功";
                case CLOSED:
                    return "退款关闭";
                case PROCESSING:
                    return "退款处理中";
                case ABNORMAL:
                    return "退款异常";
                default:
                    return "退款失败";
            }
        }
    }


    /**
     * 退款回调
     *
     * @param request
     * @return
     * @link {https://pay.weixin.qq.com/docs/merchant/apis/mini-program-payment/refund-result-notice.html}
     */
    @Transactional(rollbackFor = Exception.class)
    public String refundNotify(HttpServletRequest request) {
        // 初始化 NotificationParser
        NotificationParser parser = new NotificationParser(rsaAutoCertificateConfig);
        RefundNotification refund = parser.parse(buildNotifyRequestParam(request), RefundNotification.class);
        log.info("解析到退款通知结果：{}", JacksonUtil.json(refund));
        //todo-dpk 逻辑处理
        switch (refund.getRefundStatus()) {
            case SUCCESS:
                return "退款成功";
            case CLOSED:
                return "退款关闭";
            case PROCESSING:
                return "退款处理中";
            case ABNORMAL:
                return "退款异常";
            default:
                return "退款失败";
        }
    }

    /**
     * 退款信息
     *
     * @param orderNo
     * @return
     */
    public Refund refundInfo(String orderNo) {
        Assert.notBlank(orderNo, "订单号不能为空");
        RefundService service = new RefundService.Builder().config(rsaAutoCertificateConfig).build();
        QueryByOutRefundNoRequest request = new QueryByOutRefundNoRequest();
        request.setOutRefundNo(orderNo);
        return service.queryByOutRefundNo(request);
    }

    /**
     * 构建回调解析参数
     *
     * @param request
     * @return
     */
    private RequestParam buildNotifyRequestParam(HttpServletRequest request) {
        String body = ServletUtil.getBody(request);
        String timestamp = request.getHeader(Constant.WECHAT_PAY_TIMESTAMP);
        String nonce = request.getHeader(Constant.WECHAT_PAY_NONCE);
//        String signType = request.getHeader("Wechatpay-Signature-Type");
        String serialNo = request.getHeader(Constant.WECHAT_PAY_SERIAL);
        String signature = request.getHeader(Constant.WECHAT_PAY_SIGNATURE);
        return new RequestParam.Builder()
                .serialNumber(serialNo)
                .nonce(nonce)
                .signature(signature)
                .timestamp(timestamp)
                // 若未设置signType，默认值为 WECHATPAY2-SHA256-RSA2048
//                    .signType(signType)
                .body(body)
                .build();
    }

    /**
     * 关闭订单
     *
     * @param orderNo 订单号
     * @return
     */
    public Void closeOrder(String orderNo) {
        Assert.notBlank(orderNo, "订单号不能为空");
        JsapiServiceExtension service =
                new JsapiServiceExtension.Builder().config(rsaAutoCertificateConfig).build();
        CloseOrderRequest request = new CloseOrderRequest();
        request.setMchid(wechatPayProperties.getMchId());
        request.setOutTradeNo(orderNo);
        service.closeOrder(request);
        log.info("【微信端】关闭订单 [{}] 成功", orderNo);
        return null;
    }

}
