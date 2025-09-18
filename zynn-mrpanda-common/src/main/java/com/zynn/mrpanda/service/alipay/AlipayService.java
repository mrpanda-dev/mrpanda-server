package com.zynn.mrpanda.service.alipay;

import cn.hutool.core.lang.Assert;
import cn.hutool.extra.servlet.ServletUtil;
import com.alipay.api.AlipayClient;
import com.alipay.api.diagnosis.DiagnosisUtils;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.enums.PaymentChannelEnum;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author dingpengkai
 * @description: 支付宝支付
 * @date 2024-08-13
 */
@Slf4j
@Service
public class AlipayService {

    @Autowired
    private AlipayClient alipayClient;
    @Autowired
    private IConsts consts;
    @Autowired
    private OrderService orderService;
    @Autowired
    private AlipayProperties alipayProperties;

    public boolean payNotify(HttpServletRequest request) {
        try {
            Map<String, String> paramMap = ServletUtil.getParamMap(request);
            log.info("【支付宝回调】参数：{}", JacksonUtil.json(paramMap));
            boolean signVerified = AlipaySignature.rsaCheckV1(paramMap, alipayProperties.getAlipayPublicKey(),
                    alipayProperties.getCharset(),
                    alipayProperties.getSignType());
            if (!signVerified) {
                throw AppException.ofInternal("验签失败！");
            }
            String orderNo = paramMap.get("out_trade_no");
            String tradeNo = paramMap.get("trade_no");
            if ("TRADE_SUCCESS".equals(paramMap.get("trade_status"))) {
                // 支付成功
//                orderService.completeOrder(orderNo, tradeNo, PaymentChannelEnum.ALIPAY);
                log.info("【支付宝回调】订单 {} 处理完成", JacksonUtil.json(paramMap));
                return true;
            } else {
                throw AppException.ofInternal("订单 {} 回调 tradeStatus:{}", orderNo, paramMap.get("trade_status"));
            }
        } catch (Exception e) {
            log.error("【支付宝回调】异常", e);
            return false;
        }
    }


    public AlipayTradeQueryResponse tradeQuery(String orderNo) {
        Assert.notBlank(orderNo, "订单号不能为空");
        try {
            // 构造请求参数以调用接口
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();

            // 设置订单支付时传入的商户订单号
            model.setOutTradeNo(orderNo);

            // 设置查询选项
            List<String> queryOptions = new ArrayList<>();
            queryOptions.add("trade_settle_info");
            model.setQueryOptions(queryOptions);
            request.setBizModel(model);

            AlipayTradeQueryResponse response = alipayClient.execute(request);
            log.info("查询支付宝订单数据：{}", JacksonUtil.json(response));
            if (!response.isSuccess()) {
                // sdk版本是"4.38.0.ALL"及以上,可以参考下面的示例获取诊断链接
                String diagnosisUrl = DiagnosisUtils.getDiagnosisUrl(response);
                throw AppException.ofInternal(" 诊断链接: {}", diagnosisUrl);
            }
            return response;
        } catch (Exception e) {
            throw AppException.ofInternal("查询支付宝订单异常" + e.getMessage(), e);
        }
    }


}
