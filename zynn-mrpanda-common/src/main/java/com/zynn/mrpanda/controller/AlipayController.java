package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.service.alipay.AlipayService;
import com.zynn.mrpanda.service.alipay.TradePageService;
import com.zynn.mrpanda.service.alipay.TradeWapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * @author dingpengkai
 * @description: 支付宝接口
 * @date 2024-08-13
 */
@RestController
@RequestMapping("/alipay")
public class AlipayController {

    @Autowired
    private AlipayService alipayService;
    @Autowired
    private TradePageService tradePageService;
    @Autowired
    private TradeWapService tradeWapService;

    /**
     * 支付宝电脑网站下单
     *
     * @param orderNo 订单号
     * @return
     * @link <a href="https://opendocs.alipay.com/open-v3/2423fad5_alipay.trade.page.pay">参考文档</a>
     */
    @PostMapping(value = "/trade-page")
    public R<String> tradePage(String orderNo) {
        return R.ok(tradePageService.tradePage(orderNo));
    }

    /**
     * 支付宝手机网站下单
     *
     * @param orderNo 订单号
     * @return
     * @link <a href="https://opendocs.alipay.com/open/29ae8cb6_alipay.trade.wap.pay?scene=21&pathHash=1ef587fd">参考文档</a>
     */
    @PostMapping(value = "/trade-wap")
    public R<String> tradeWap(String orderNo) {
        return R.ok(tradeWapService.tradeWap(orderNo));
    }

    /**
     * 支付宝异步回调
     *
     * @param request
     * @return
     * @link <a href="https://opendocs.alipay.com/open/270/105902?pathHash=d5cd617e">参考文档</a>
     */
    @SaIgnore
    @PostMapping("/pay-notify")
    public String payNotify(HttpServletRequest request) {
        boolean b = alipayService.payNotify(request);
        return b ? "success" : "failure";
    }

    /**
     * 支付宝订单查询
     * @param orderNo 订单号
     * @return
     * @link <a href="https://opendocs.alipay.com/open/bff76748_alipay.trade.query?scene=23&pathHash=e3ddce1d">参考文档</a>
     */
    @GetMapping("/trade-query")
    public R<AlipayTradeQueryResponse> tradeQuery(String orderNo) {
        return R.ok(alipayService.tradeQuery(orderNo));
    }


}
