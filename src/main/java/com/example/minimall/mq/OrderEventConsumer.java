package com.example.minimall.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("mq")
@ConditionalOnProperty(prefix = "mall.mq", name = "enabled", havingValue = "true")
@RocketMQMessageListener(
        topic = "${mall.mq.topic}",
        consumerGroup = "mini_mall_order_consumer_group"
)
public class OrderEventConsumer implements RocketMQListener<OrderCreatedEvent> {

    @Override
    public void onMessage(OrderCreatedEvent event) {
        log.info("收到订单消息: orderNo={}, userId={}, amount={}",
                event.getOrderNo(), event.getUserId(), event.getTotalAmount());
    }
}
