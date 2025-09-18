//package com.zynn.mrpanda.mq;
//
//import cn.hutool.core.util.IdUtil;
//import com.zynn.mrpanda.common.config.RabbitMQConfig;
//import com.zynn.mrpanda.model.mq.PointsChangeMessage;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
///**
// * 积分消息生产者
// */
//@Slf4j
//@Service
//public class PointsMessageProducer {
//
//    @Autowired
//    private RabbitTemplate rabbitTemplate;
//
//
//    /**
//     * 发送积分变动消息
//     */
//    public void sendPointsChangeMessage(PointsChangeMessage message) {
//        try {
//            //ID确保幂等性
//            if (message.getMessageId() == null) {
//                message.setMessageId(IdUtil.randomUUID());
//            }
//
//            //创建时间
//            if (message.getCreateTime() == null) {
//                message.setCreateTime(LocalDateTime.now());
//            }
//
//            //根据积分变动数量决定发送到哪个队列
//            String routingKey = message.getPointsChange().compareTo(BigDecimal.ZERO) >= 0
//                    ? RabbitMQConfig.POINTS_ADD_ROUTING_KEY
//                    : RabbitMQConfig.POINTS_DEDUCT_ROUTING_KEY;
//
//            rabbitTemplate.convertAndSend(RabbitMQConfig.POINTS_EXCHANGE, routingKey, message);
//
//            log.info("发送积分变动消息成功 - messageId: {}, userId: {}, pointsChange: {}, sourceType: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange(), message.getSourceType());
//
//        } catch (Exception e) {
//            log.error("发送积分变动消息失败 - userId: {}, pointsChange: {}",
//                    message.getUserId(), message.getPointsChange(), e);
//            throw new RuntimeException("发送积分变动消息失败", e);
//        }
//    }
//    /**
//     * 用户完成任务增加积分
//     */
//    public void sendUserTaskReward(Long userId, Long taskId, BigDecimal points, String taskTitle) {
//        PointsChangeMessage message = PointsChangeMessage.builder()
//                .userId(userId)
//                .pointsChange(points)
//                .recordType(1) // 用户任务获得
//                .sourceType("TASK")
//                .sourceId(taskId)
//                .title("完成任务获得积分")
//                .description("完成任务：" + taskTitle)
//                .businessType("USER_TASK_COMPLETE")
//                .build();
//        sendPointsChangeMessage(message);
//    }
//
//
////    /**
////     * 商家绑定理事加积分
////     */
////    public void sendMerchantBindDirectorReward(Long merchantId, BigDecimal points) {
////        PointsChangeMessage message = PointsChangeMessage.builder()
////                .userId(merchantId)
////                .pointsChange(points)
////                .recordType(3) // 商家购买
////                .sourceType("SYSTEM")
////                .title("绑定理事奖励")
////                .description("成功绑定理事获得积分奖励")
////                .businessType("MERCHANT_BIND_DIRECTOR")
////                .build();
////        sendPointsChangeMessage(message);
////    }
////
////    /**
////     * 用户完成游戏加积分
////     */
////    public void sendUserGameReward(Long userId, Long gameId, BigDecimal points, String gameName) {
////        PointsChangeMessage message = PointsChangeMessage.builder()
////                .userId(userId)
////                .pointsChange(points)
////                .recordType(5) // 系统赠送
////                .sourceType("ACTIVITY")
////                .sourceId(gameId)
////                .title("完成游戏获得积分")
////                .description("完成游戏：" + gameName)
////                .businessType("USER_GAME_COMPLETE")
////                .build();
////        sendPointsChangeMessage(message);
////    }
////
////    /**
////     * 用户消费订单分红加积分
////     */
////    public void sendUserOrderDividend(Long userId, Long orderId, BigDecimal points) {
////        PointsChangeMessage message = PointsChangeMessage.builder()
////                .userId(userId)
////                .pointsChange(points)
////                .recordType(5) // 系统赠送
////                .sourceType("CONSUME")
////                .sourceId(orderId)
////                .title("消费分红")
////                .description("消费订单分红获得积分")
////                .businessType("USER_ORDER_DIVIDEND")
////                .build();
////        sendPointsChangeMessage(message);
////    }
////
////    /**
////     * 商家购买积分
////     */
////    public void sendMerchantPurchasePoints(Long merchantId, Long orderId, BigDecimal points) {
////        PointsChangeMessage message = PointsChangeMessage.builder()
////                .userId(merchantId)
////                .pointsChange(points)
////                .recordType(3) // 商家购买
////                .sourceType("PURCHASE")
////                .sourceId(orderId)
////                .title("购买积分")
////                .description("商家购买积分充值")
////                .businessType("MERCHANT_PURCHASE_POINTS")
////                .build();
////        sendPointsChangeMessage(message);
////    }
//
//    /**
//     * 商家发布任务扣除积分
//     */
//    public void sendMerchantTaskDeduct(Long merchantId, Long taskId, BigDecimal points, String taskTitle) {
//        PointsChangeMessage message = PointsChangeMessage.builder()
//                .userId(merchantId)
//                .pointsChange(points.negate()) // 转为负数
//                .recordType(4) // 商家消费扣除
//                .sourceType("TASK")
//                .sourceId(taskId)
//                .title("发布任务扣除积分")
//                .description("发布任务：" + taskTitle)
//                .businessType("MERCHANT_PUBLISH_TASK")
//                .build();
//        sendPointsChangeMessage(message);
//    }
//
////    /**
////     * 用户兑换抵扣券扣除积分
////     */
////    public void sendUserExchangeDeduct(Long userId, Long exchangeId, BigDecimal points, String exchangeName) {
////        PointsChangeMessage message = PointsChangeMessage.builder()
////                .userId(userId)
////                .pointsChange(points.negate()) // 转为负数
////                .recordType(2) // 用户消费扣除
////                .sourceType("CONSUME")
////                .sourceId(exchangeId)
////                .title("兑换抵扣券")
////                .description("兑换：" + exchangeName)
////                .businessType("USER_EXCHANGE_DEDUCT")
////                .build();
////        sendPointsChangeMessage(message);
////    }
////
//
//
//
//}
