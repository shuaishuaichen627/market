package com.enterprise.marketing.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ 配置
 */
@Configuration
public class RabbitMQConfig {

    /**
     * 营销交换机
     */
    @Bean
    public TopicExchange marketingExchange() {
        return new TopicExchange("marketing.exchange", true, false);
    }

    /**
     * 延迟交换机（需要安装 rabbitmq_delayed_message_exchange 插件）
     */
    @Bean
    public CustomExchange delayExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "topic");
        return new CustomExchange("delay.exchange", "x-delayed-message", true, false, args);
    }

    /**
     * 拼团队列
     */
    @Bean
    public Queue groupBuyQueue() {
        return new Queue("marketing.groupbuy.queue", true);
    }

    /**
     * 拼团超时队列
     */
    @Bean
    public Queue groupBuyTimeoutQueue() {
        return new Queue("marketing.groupbuy.timeout.queue", true);
    }

    /**
     * 死信队列
     */
    @Bean
    public Queue deadLetterQueue() {
        return new Queue("marketing.dead.letter.queue", true);
    }

    /**
     * 绑定拼团队列
     */
    @Bean
    public Binding groupBuyBinding() {
        return BindingBuilder.bind(groupBuyQueue())
                .to(marketingExchange())
                .with("groupbuy.#");
    }

    /**
     * 绑定拼团超时队列
     */
    @Bean
    public Binding groupBuyTimeoutBinding() {
        return BindingBuilder.bind(groupBuyTimeoutQueue())
                .to(delayExchange())
                .with("marketing.groupbuy")
                .noargs();
    }

    /**
     * JSON 消息转换器
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate 配置
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        
        // 消息发送确认
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                // 消息发送失败，记录日志或重试
                System.err.println("消息发送失败: " + cause);
            }
        });
        
        // 消息返回确认
        template.setReturnsCallback(returned -> {
            System.err.println("消息被退回: " + returned.getMessage());
        });
        
        return template;
    }

    /**
     * 消费者配置
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setConcurrentConsumers(5);
        factory.setMaxConcurrentConsumers(10);
        factory.setPrefetchCount(10);
        return factory;
    }
}

