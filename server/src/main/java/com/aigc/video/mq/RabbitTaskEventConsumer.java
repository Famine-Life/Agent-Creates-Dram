package com.aigc.video.mq;

import com.aigc.video.domain.EventInbox;
import com.aigc.video.mapper.EventInboxMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 消费 RabbitMQ 任务事件，放入本地唤醒队列，与 DB Outbox 共用同一提交路径。 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "aigc.mq", name = "type", havingValue = "rabbitmq")
public class RabbitTaskEventConsumer {

    private static final String CONSUMER = "task-wakeup";

    private final TaskWakeupQueue wakeupQueue;
    private final EventInboxMapper inboxMapper;
    private final ObjectMapper objectMapper;

    /** 收到任务事件后按 event_inbox 幂等去重，再放入本地唤醒队列；非法消息直接丢弃以免阻塞队列。 */
    @RabbitListener(queues = "${aigc.mq.queue:aigc.task.dispatch}")
    public void onMessage(String message) {
        TaskEvent event = parse(message);
        if (event == null) {
            return;
        }
        if (consumed(event.eventId())) {
            return;
        }
        wakeupQueue.offer(event.taskId());
        markConsumed(event.eventId());
    }

    /** 兼容纯任务 ID 旧消息与含 eventId 的 JSON 消息；无法解析时返回 null。 */
    private TaskEvent parse(String message) {
        if (message == null || message.isBlank()) {
            return null;
        }
        String text = message.trim();
        if (text.startsWith("{")) {
            try {
                JsonNode node = objectMapper.readTree(text);
                JsonNode taskId = node.get("taskId");
                if (taskId == null || !taskId.canConvertToLong()) {
                    return null;
                }
                JsonNode eventId = node.get("eventId");
                return new TaskEvent(eventId == null || eventId.isNull() ? null : eventId.asText(),
                        taskId.asLong());
            } catch (Exception e) {
                return null;
            }
        }
        try {
            return new TaskEvent(null, Long.valueOf(text));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private boolean consumed(String eventId) {
        if (eventId == null) {
            return false;
        }
        return inboxMapper.selectCount(Wrappers.<EventInbox>lambdaQuery()
                .eq(EventInbox::getEventId, eventId)
                .eq(EventInbox::getConsumer, CONSUMER)) > 0;
    }

    private void markConsumed(String eventId) {
        if (eventId == null) {
            return;
        }
        EventInbox inbox = new EventInbox();
        inbox.setEventId(eventId);
        inbox.setConsumer(CONSUMER);
        inbox.setProcessedAt(LocalDateTime.now());
        try {
            inboxMapper.insert(inbox);
        } catch (DuplicateKeyException ignored) {
            // 并发重复消息由 (event_id, consumer) 唯一键兜底
        }
    }

    private record TaskEvent(String eventId, Long taskId) {
    }
}
