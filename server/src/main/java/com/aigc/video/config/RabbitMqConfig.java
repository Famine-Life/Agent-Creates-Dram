package com.aigc.video.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/** 仅在启用 RabbitMQ 时声明任务队列与死信队列。 */
@Configuration
@ConditionalOnProperty(prefix = "aigc.mq", name = "type", havingValue = "rabbitmq")
public class RabbitMqConfig {

    @Value("${aigc.mq.queue:aigc.task.dispatch}")
    private String queue;

    @Value("${aigc.mq.dead-letter-queue:aigc.task.dispatch.dlq}")
    private String deadLetterQueue;

    @Value("${aigc.mq.dead-letter-exchange:aigc.task.dlx}")
    private String deadLetterExchange;

    /** 死信交换机：被拒绝或过期的任务消息统一转入死信队列。 */
    @Bean
    DirectExchange taskDeadLetterExchange() {
        return new DirectExchange(deadLetterExchange, true, false);
    }

    /** 死信队列，供运维排查与手动重放。 */
    @Bean
    Queue taskDeadLetterQueue() {
        return new Queue(deadLetterQueue, true);
    }

    /** 死信队列按死信路由键绑定到死信交换机。 */
    @Bean
    Binding taskDeadLetterBinding() {
        return BindingBuilder.bind(taskDeadLetterQueue())
                .to(taskDeadLetterExchange())
                .with(deadLetterQueue);
    }

    /** 声明持久化任务队列，并配置 DLX 把无法消费的消息转入死信队列。 */
    @Bean
    Queue taskDispatchQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", deadLetterExchange);
        args.put("x-dead-letter-routing-key", deadLetterQueue);
        return new Queue(queue, true, false, false, args);
    }
}
