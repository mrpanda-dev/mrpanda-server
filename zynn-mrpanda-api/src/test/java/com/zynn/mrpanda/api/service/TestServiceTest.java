package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.OrderService;
import com.zynn.mrpanda.service.TaskParticipationService;
import com.zynn.mrpanda.service.task.TaskRedisService;
import com.zynn.mrpanda.service.task.strategy.PaymentTaskCompletionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @author caibq
 * @date 2025/6/24
 * @description:
 */
@Slf4j
public class TestServiceTest extends BaseTest {

    @Resource
    private TaskRedisService taskRedisService;

    @Resource
    private PaymentTaskCompletionStrategy paymentTaskCompletionStrategy;

    @Resource
    private TaskParticipationService taskParticipationService;

    @Resource
    private OrderService orderService;

    /**
     * redis初始化任务数
     */
    @Test
    public void testGetTest() {
        taskRedisService.initTaskParticipationData(2l, 100, LocalDateTime.now().plusDays(30));
    }
    /**
     * 用户参与任务
     */
    @Test
    public void testParticipateTask() {
        taskParticipationService.participateTask(2l, 1l);
    }


    /**
     * 订单校验任务是否完成  一个订单幂等执行一次
     */
    @Test
    public void testOrderCheck() {
        Order order = orderService.lambdaQuery().eq(Order::getId, 1L).one();

        boolean taskCompleted = paymentTaskCompletionStrategy.isTaskCompleted(order);
        log.info("订单校验任务是否完成：{}", taskCompleted);

    }

    /**
     * 结束任务的释放商家积分
     */
    @Test
    public void testReleaseMerchantPoints() {
        taskParticipationService.updateExpiredTaskStatus();
    }



}
