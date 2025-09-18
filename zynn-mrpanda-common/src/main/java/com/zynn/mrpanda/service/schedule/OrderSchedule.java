package com.zynn.mrpanda.service.schedule;

import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.OrderStatusEnum;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author dingpengkai
 * @description: 订单定时任务
 * @date 2024-08-15
 */
@Slf4j
@Component
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('order')}"
)
public class OrderSchedule extends BaseSchedule {

    @Autowired
    private OrderService orderService;

    @Async
    @Scheduled(cron = "0 0/5 * * * ?")
    @Override
    public void run() {
        wrapRun(RedisConsts.LockEnum.order_cancel_lock.getKey(), "订单自动取消", 5L, TimeUnit.MINUTES, () -> {
            List<Order> orders =
                    orderService.lambdaQuery().eq(Order::getOrderStatus, OrderStatusEnum.WAITPAY.name()).list();
            //待取消订单号 订单创建 15 分钟后待支付的订单
            Set<String> orderNos =
                    orders.stream().filter(order -> LocalDateTime.now().isAfter(order.getCreateTime().plusMinutes(15)))
                            .map(Order::getOrderNo).collect(Collectors.toSet());
            orderService.cancelOrder(orderNos, OrderStatusEnum.CANCELLED);
        });
    }


}
