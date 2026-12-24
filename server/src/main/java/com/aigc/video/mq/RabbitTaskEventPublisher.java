package com.aigc.video.mq;

import com.aigc.video.domain.EventOutbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** aigc.mq.type=rabbitmq 时把 Outbox 事件转发到消息队列。 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "aigc.mq", name = "type", havingValue = "rabbitmq")
public class RabbitTaskEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${aigc.mq.queue:aigc.task.dispatch}")
    private String queue;

    /** 将事件 ID 与聚合 ID 发送到任务队列，消费端据此做幂等。 */
    public void publish(EventOutbox event) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("eventId", event.getEventId());
        message.put("taskId", event.getAggregateId());
        try {
            rabbitTemplate.convertAndSend(queue, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Outbox 事件序列化失败 eventId=" + event.getEventId(), e);
        }
    }
}
