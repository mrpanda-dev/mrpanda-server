package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.paypal.CreateOrderParam;
import com.zynn.mrpanda.service.PaypalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dingpengkai
 * @description: paypal 支付相关接口
 * @date 2024-07-17
 */
@RestController
@RequestMapping("/paypal")
public class PaypalController {

    @Autowired
    private PaypalService paypalService;

    /**
     * 创建订单
     * @param param
     * @return
     */
    @SaIgnore
    @PostMapping("/create-order")
    public R<String> createOrder(@Validated @RequestBody CreateOrderParam param) {
        return R.ok(paypalService.createOrder(param));
    }








}
