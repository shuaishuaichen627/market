package com.enterprise.marketing.mq;

import com.enterprise.marketing.service.GroupBuyService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * 拼团消息消费者
 */
@Slf4j
@Component
public class GroupBuyMessageConsumer {

    @Resource
    private GroupBuyService groupBuyService;

    /**
     * 消费拼团超时消息
     */
    @RabbitListener(queues = "#{@groupBuyTimeoutQueue.name}", ackMode = "MANUAL")
    public void handleGroupBuyTimeout(String groupNo, Message message, Channel channel) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("收到拼团超时消息: groupNo={}", groupNo);
            groupBuyService.groupBuyTimeout(groupNo);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("处理拼团超时消息失败: groupNo={}", groupNo, e);
            try {
                // 消息重试3次后进入死信队列
                if (message.getMessageProperties().getRedelivered()) {
                    channel.basicReject(deliveryTag, false);
                } else {
                    channel.basicNack(deliveryTag, false, true);
                }
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }
}

