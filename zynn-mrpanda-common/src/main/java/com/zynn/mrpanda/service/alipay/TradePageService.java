package com.zynn.mrpanda.service.alipay;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.diagnosis.DiagnosisUtils;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

/**
 * @author dingpengkai
 * @description: 电脑网站支付
 * @date 2024-08-15
 */
@Slf4j
@Service
public class TradePageService extends AlipayService {
    @Autowired
    private AlipayClient alipayClient;
    @Autowired
    private IConsts consts;
    @Autowired
    private OrderService orderService;
    @Autowired
    private AlipayProperties alipayProperties;

    public String tradePage(String orderNo) {
        try {
//            Order order = orderService.checkOrder(orderNo);
            // 构造请求参数以调用接口
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            AlipayTradePagePayModel model = new AlipayTradePagePayModel();

            // 设置订单标题
            model.setSubject(consts.project().getDesc());
            // 设置产品码
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            // 设置商户订单号
            model.setOutTradeNo(orderNo);
            // 设置订单总金额
//            model.setTotalAmount(order.getPaymentAmount().toString());
            model.setQrPayMode("4");
            model.setQrcodeWidth(134L);
            request.setBizModel(model);
            //支付完成异步通知地址
            request.setNotifyUrl(alipayProperties.getNotifyUrl());
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request, HttpMethod.POST.name());
            String pageRedirectionData = response.getBody();
            log.info("【支付宝电脑网站】统一下单返回数据：\n{}", pageRedirectionData);
            if (!response.isSuccess()) {
                // sdk版本是"4.38.0.ALL"及以上,可以参考下面的示例获取诊断链接
                String diagnosisUrl = DiagnosisUtils.getDiagnosisUrl(response);
                throw AppException.ofInternal("下单失败，诊断链接: {}", diagnosisUrl);
            }
            return pageRedirectionData;
        } catch (AlipayApiException e) {
            throw AppException.ofInternal("【支付宝电脑网站】统一下单异常" + e.getErrMsg(), e);
        }
    }


}
