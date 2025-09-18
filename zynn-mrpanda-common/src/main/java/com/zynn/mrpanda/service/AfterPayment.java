package com.zynn.mrpanda.service;


import com.zynn.mrpanda.model.dto.OrderDTO;

/**
 * 支付后的处理
 */
public interface AfterPayment {

    /**
     * 支付成功后的拓展处理
     * @param order 订单
     */
    void process(OrderDTO order);

}
