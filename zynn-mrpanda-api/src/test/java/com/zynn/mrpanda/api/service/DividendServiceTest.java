package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.DividendService;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import javax.annotation.Resource;

/**
 * @author caibq
 * @date 2025/6/18
 * @description: 用户分红加积分测试类
 */
@Slf4j
public class DividendServiceTest extends BaseTest {

    @Resource
    private DividendService dividendService;

    @Resource
    private OrderService orderService;

    @Test
    public void testAddDividend() {
        Order one = orderService.lambdaQuery().eq(Order::getId, 1).one();
        dividendService.recordOrderInnerDividend(one);

        dividendService.recordOrderDividend(one);


    }



}
