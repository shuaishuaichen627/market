package com.enterprise.marketing.mq;

import com.enterprise.common.constant.MQConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 拼团消息生产者
 */
@Slf4j
@Component
public class GroupBuyMessageProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送拼团超时延迟消息
     */
    public void sendGroupBuyTimeoutMessage(String groupNo, Integer timeoutHours) {
        try {
            MessageProperties properties = new MessageProperties();
            properties.setDelay((int) (timeoutHours * 60 * 60 * 1000L));
            Message message = new Message(groupNo.getBytes(), properties);
            
            rabbitTemplate.convertAndSend(
                MQConstants.DELAY_EXCHANGE,
                MQConstants.GROUP_BUY_ROUTING_KEY,
                message
            );
            
            log.info("发送拼团超时延迟消息: groupNo={}, timeoutHours={}", groupNo, timeoutHours);
        } catch (Exception e) {
            log.error("发送拼团超时消息失败: groupNo={}", groupNo, e);
        }
    }

    /**
     * 发送拼团成功消息
     */
    public void sendGroupBuySuccessMessage(String groupNo) {
        try {
            rabbitTemplate.convertAndSend(
                MQConstants.MARKETING_EXCHANGE,
                "groupbuy.success",
                groupNo
            );
            log.info("发送拼团成功消息: groupNo={}", groupNo);
        } catch (Exception e) {
            log.error("发送拼团成功消息失败: groupNo={}", groupNo, e);
        }
    }

    /**
     * 发送拼团失败消息
     */
    public void sendGroupBuyFailMessage(String groupNo) {
        try {
            rabbitTemplate.convertAndSend(
                MQConstants.MARKETING_EXCHANGE,
                "groupbuy.fail",
                groupNo
            );
            log.info("发送拼团失败消息: groupNo={}", groupNo);
        } catch (Exception e) {
            log.error("发送拼团失败消息失败: groupNo={}", groupNo, e);
        }
    }
}

