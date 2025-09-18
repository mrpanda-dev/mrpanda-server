//package com.zynn.mrpanda.common.config;
//
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import org.springframework.amqp.core.*;
//import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
//import org.springframework.amqp.support.converter.MessageConverter;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.SerializationFeature;
//import com.fasterxml.jackson.databind.DeserializationFeature;
//
///**
// * RabbitMQ配置类
// */
//@Configuration
//public class RabbitMQConfig {
//    // 积分相关常量
//    public static final String POINTS_EXCHANGE = "points.exchange";
//    //用户自己加积分
//    public static final String POINTS_ADD_QUEUE = "points.add.queue";
//    //用户自己减积分
//    public static final String POINTS_DEDUCT_QUEUE = "points.deduct.queue";
//    public static final String POINTS_ADD_ROUTING_KEY = "points.add";
//    public static final String POINTS_DEDUCT_ROUTING_KEY = "points.deduct";
//
//    // 死信队列相关
//    public static final String POINTS_DLX_EXCHANGE = "points.dlx.exchange";
//    public static final String POINTS_DLX_QUEUE = "points.dlx.queue";
//    public static final String POINTS_DLX_ROUTING_KEY = "points.dlx";
//
//
//    /**
//     * 消息转换器 - 使用JSON格式
//     */
//    @Bean
//    public MessageConverter messageConverter() {
//        ObjectMapper objectMapper = new ObjectMapper();
//
//        // 注册JSR310模块以支持Java 8时间类型
//        objectMapper.registerModule(new JavaTimeModule());
//
//        // 配置序列化选项
//        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
//
//        // 通过构造函数传入ObjectMapper
//        return new Jackson2JsonMessageConverter(objectMapper);
//    }
//
//
//    /**
//     * RabbitTemplate配置
//     */
//    @Bean
//    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
//        RabbitTemplate template = new RabbitTemplate(connectionFactory);
//        template.setMessageConverter(messageConverter());
//        return template;
//    }
//
//    /**
//     * 监听器容器工厂
//     */
//    @Bean
//    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
//        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
//        factory.setConnectionFactory(connectionFactory);
//        factory.setMessageConverter(messageConverter());
//        factory.setConcurrentConsumers(2);
//        factory.setMaxConcurrentConsumers(5);
//        factory.setPrefetchCount(1);
//        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
//        return factory;
//    }
//    /**
//     * 积分交换机
//     */
//    @Bean
//    public DirectExchange pointsExchange() {
//        return new DirectExchange(POINTS_EXCHANGE, true, false);
//    }
//    /**
//     * 积分增加队列
//     */
//    @Bean
//    public Queue pointsAddQueue() {
//        return QueueBuilder.durable(POINTS_ADD_QUEUE)
//                .withArgument("x-dead-letter-exchange", POINTS_DLX_EXCHANGE)
//                .withArgument("x-dead-letter-routing-key", POINTS_DLX_ROUTING_KEY)
//                .withArgument("x-message-ttl", 3600000) // 60分钟TTL
//                .build();
//    }
//    /**
//     * 积分扣除队列
//     */
//    @Bean
//    public Queue pointsDeductQueue() {
//        return QueueBuilder.durable(POINTS_DEDUCT_QUEUE)
//                .withArgument("x-dead-letter-exchange", POINTS_DLX_EXCHANGE)
//                .withArgument("x-dead-letter-routing-key", POINTS_DLX_ROUTING_KEY)
//                .withArgument("x-message-ttl", 3600000) // 60分钟TTL
//                .build();
//    }
//
//
//    /**
//     * 死信交换机
//     */
//    @Bean
//    public DirectExchange pointsDlxExchange() {
//        return new DirectExchange(POINTS_DLX_EXCHANGE, true, false);
//    }
//
//    /**
//     * 死信队列
//     */
//    @Bean
//    public Queue pointsDlxQueue() {
//        return QueueBuilder.durable(POINTS_DLX_QUEUE).build();
//    }
//
//    /**
//     * 绑定积分增加队列到交换机
//     */
//    @Bean
//    public Binding pointsAddBinding() {
//        return BindingBuilder.bind(pointsAddQueue()).to(pointsExchange()).with(POINTS_ADD_ROUTING_KEY);
//    }
//    /**
//     * 绑定积分扣除队列到交换机
//     */
//    @Bean
//    public Binding pointsDeductBinding() {
//        return BindingBuilder.bind(pointsDeductQueue()).to(pointsExchange()).with(POINTS_DEDUCT_ROUTING_KEY);
//    }
//
//    /**
//     * 绑定死信队列到死信交换机
//     */
//    @Bean
//    public Binding pointsDlxBinding() {
//        return BindingBuilder.bind(pointsDlxQueue()).to(pointsDlxExchange()).with(POINTS_DLX_ROUTING_KEY);
//    }
//
//}
