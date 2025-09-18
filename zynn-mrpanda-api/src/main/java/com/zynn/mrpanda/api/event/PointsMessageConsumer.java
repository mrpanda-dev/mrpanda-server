//package com.zynn.mrpanda.api.event;
//
//
//import com.rabbitmq.client.Channel;
//import com.zynn.mrpanda.common.consts.RedisConsts;
//import org.springframework.amqp.core.Message;
//import com.zynn.mrpanda.common.config.RabbitMQConfig;
//import com.zynn.mrpanda.model.mq.PointsChangeMessage;
//import com.zynn.mrpanda.service.PointsService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//
//import java.io.IOException;
//import java.util.concurrent.TimeUnit;
//
///**
// * 积分消息消费者
// */
//@Slf4j
//@Service
//public class PointsMessageConsumer {
//
//    @Autowired
//    private PointsService pointsService;
//
//    @Autowired
//    private RedisTemplate<String, String> redisTemplate;
//
//
//    /**
//     * 消费积分增加消息
//     */
//    @RabbitListener(queues = RabbitMQConfig.POINTS_ADD_QUEUE)
//    public void handlePointsAdd(PointsChangeMessage message, Message mqMessage, Channel channel) throws IOException {
//        long deliveryTag = mqMessage.getMessageProperties().getDeliveryTag();
//
//        try {
//            // 幂等性检查
//            if (!checkIdempotent(message.getMessageId())) {
//                log.warn("重复消息，跳过处理 - messageId: {}", message.getMessageId());
//                channel.basicAck(deliveryTag, false);
//                return;
//            }
//
//            log.info("开始处理积分增加消息 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange());
//
//            // todo处理积分增加
////            pointsService.addPoints(message);
//
//            // 标记消息为已处理
//            markMessageProcessed(message.getMessageId());
//            // 确认消息
//            channel.basicAck(deliveryTag, false);
//            log.info("积分增加处理成功 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange());
//
//        } catch (Exception e) {
//            log.error("处理积分增加消息失败 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange(), e);
//
//            // 处理消息错误
//            handleMessageError(message, mqMessage, channel, deliveryTag, e);
//        }
//    }
//    /**
//     * 消费积分扣除消息
//     */
//    @RabbitListener(queues = RabbitMQConfig.POINTS_DEDUCT_QUEUE)
//    public void handlePointsDeduct(PointsChangeMessage message, Message mqMessage, Channel channel) throws IOException {
//        long deliveryTag = mqMessage.getMessageProperties().getDeliveryTag();
//
//        try {
//            // 幂等性检查
//            if (!checkIdempotent(message.getMessageId())) {
//                log.warn("重复消息，跳过处理 - messageId: {}", message.getMessageId());
//                channel.basicAck(deliveryTag, false);
//                return;
//            }
//
//            log.info("开始处理积分扣除消息 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange());
//
//            // todo处理积分扣除
////            pointsService.deductPoints(message);
//            markMessageProcessed(message.getMessageId());
//            channel.basicAck(deliveryTag, false);
//
//            log.info("积分扣除处理成功 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange());
//
//        } catch (Exception e) {
//            log.error("处理积分扣除消息失败 - messageId: {}, userId: {}, points: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange(), e);
//
//
//            handleMessageError(message, mqMessage, channel, deliveryTag, e);
//        }
//    }
//
//    /**
//     * 处理死信队列消息
//     */
//    @RabbitListener(queues = RabbitMQConfig.POINTS_DLX_QUEUE)
//    public void handleDeadLetter(PointsChangeMessage message, Message mqMessage, Channel channel) throws IOException {
//        long deliveryTag = mqMessage.getMessageProperties().getDeliveryTag();
//
//        try {
//            log.error("收到死信消息 - messageId: {}, userId: {}, points: {}, businessType: {}",
//                    message.getMessageId(), message.getUserId(), message.getPointsChange(), message.getBusinessType());
//
//            // TODO: 这里可以实现告警、人工处理等逻辑
//            // 比如发送邮件、短信通知管理员
//
//            // 确认死信消息
//            channel.basicAck(deliveryTag, false);
//
//        } catch (Exception e) {
//            log.error("处理死信消息失败 - messageId: {}", message.getMessageId(), e);
//            channel.basicNack(deliveryTag, false, false);
//        }
//    }
//
//    /**
//     * 幂等性检查
//     */
//    private boolean checkIdempotent(String messageId) {
//        String key = RedisConsts.PointsEnum.points_idempotent.getKey() + messageId;
//        String result = redisTemplate.opsForValue().get(key);
//        return result == null;
//    }
//
//    /**
//     * 标记消息为已处理
//     */
//    private void markMessageProcessed(String messageId) {
//        String key = RedisConsts.PointsEnum.points_idempotent.getKey() + messageId;
//        // 设置24小时过期时间
//        redisTemplate.opsForValue().set(key, "processed", 24, TimeUnit.HOURS);
//    }
//    /**
//     * 处理消息错误
//     */
//    private void handleMessageError(PointsChangeMessage message, Message mqMessage, Channel channel,
//                                    long deliveryTag, Exception e) throws IOException {
//
//        Integer retryCount = (Integer) mqMessage.getMessageProperties().getHeaders().get("x-retry-count");
//        if (retryCount == null) {
//            retryCount = 0;
//        }
//
//        if (retryCount < 3) {
//            mqMessage.getMessageProperties().setHeader("x-retry-count", retryCount + 1);
//            channel.basicNack(deliveryTag, false, true);
//            log.warn("消息处理失败，重试第{}次 - messageId: {}", retryCount + 1, message.getMessageId());
//        } else {
//            channel.basicNack(deliveryTag, false, false);
//            log.error("消息处理失败，超过最大重试次数，进入死信队列 - messageId: {}", message.getMessageId());
//        }
//    }
//
//
//
//
//}
