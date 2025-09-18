//package com.zynn.mrpanda.api.service;
//
//import com.zynn.mrpanda.BaseTest;
//import com.zynn.mrpanda.mq.PointsMessageProducer;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.math.BigDecimal;
//
///**
// * 积分
// */
//@Slf4j
//public class PointsUsageExample extends BaseTest {
//
//    @Autowired
//    private PointsMessageProducer pointsMessageProducer;
//
//    /**
//     * 用户完成任务示例
//     */
//    @Test
//    public void userCompleteTask() {
//        Long userId = 1001L;
//        Long taskId = 2001L;
//        BigDecimal points = new BigDecimal("50");
//        String taskTitle = "观看广告任务";
////        pointsMessageProducer.sendPointsChangeMessage();
//        pointsMessageProducer.sendUserTaskReward(userId, taskId, points, taskTitle);
//    }
//
//    /**
//     * 商家发布任务示例
//     */
//    public void merchantPublishTask() {
//        Long merchantId = 3001L;
//        Long taskId = 2002L;
//        BigDecimal points = new BigDecimal("1000");
//        String taskTitle = "新品推广任务";
//
////        pointsMessageProducer.sendMerchantTaskDeduct(merchantId, taskId, points, taskTitle);
//    }
//
//    /**
//     * 用户兑换商品示例
//     */
//    public void userExchangePrize() {
//        Long userId = 1001L;
//        Long exchangeId = 4001L;
//        BigDecimal points = new BigDecimal("200");
//        String exchangeName = "10元优惠券";
//
////        pointsMessageProducer.sendUserExchangeDeduct(userId, exchangeId, points, exchangeName);
//    }
//}
