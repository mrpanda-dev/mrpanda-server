package com.zynn.mrpanda.service;


import com.zynn.mrpanda.model.param.paypal.CreateOrderParam;

/**
 * @author:  dingpengkai
 * @date:  2024/7/17 11:22
 */
public interface PaypalService {

    String baseUrl = "https://api-m.paypal.com";
    String clientId = "AWzMLSAUDv1yOi_TW13lHolThVZDPYhtq54sTv3xV_P3A8AeLfjwv-Zsc50ork3Xr5I2WW_3kMiJnH-5";
    String secretKey = "EJnXKKf0-7b4JnFIjxS0LbvmfzwMxj4VQfXkQL1-l-2qxlt74kO8_DWR_Pa36duxLtyEiEUDAFPmjruw";


    String createOrder(CreateOrderParam param);
}
