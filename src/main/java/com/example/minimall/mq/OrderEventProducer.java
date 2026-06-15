package com.example.minimall.mq;

import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("mq")
@ConditionalOnProperty(prefix = "mall.mq", name = "enabled", havingValue = "true")
public class OrderEventProducer {

    private final RocketMQTemplate rocketMQTemplate;

    @Value("${mall.mq.topic}")
    private String topic;

    @Value("${mall.mq.tag}")
    private String tag;

    public void sendOrderCreated(OrderCreatedEvent event) {
        rocketMQTemplate.convertAndSend(topic + ":" + tag, event);
    }
}
