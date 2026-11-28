package com.hoandev.pinedrink.realtime.impl;

import com.hoandev.pinedrink.configuration.RabbitMqProperties;
import com.hoandev.pinedrink.realtime.RealtimeEvent;
import com.hoandev.pinedrink.realtime.RealtimeEventPublisher;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
/**
 * Implementation of the realtime event publisher using RabbitMQ.
 * bắn event vào RabbitMQ trước.
 * Ví dụ
 * OrderService
 *    ↓
 * RabbitRealtimeEventPublisher
 *    ↓
 * RabbitMQ
 *    ↓
 * Realtime listener/consumer
 *    ↓
 * WebSocket/STOMP
 *    ↓
 * Client
 */
@Service
public class RabbitRealtimeEventPublisher implements RealtimeEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitMqProperties rabbitMqProperties;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param rabbitTemplate client gửi thông điệp RabbitMQ
     * @param rabbitMqProperties cấu hình exchange, queue và khóa định tuyến
     */
    public RabbitRealtimeEventPublisher(RabbitTemplate rabbitTemplate, RabbitMqProperties rabbitMqProperties) {
        this.rabbitTemplate = rabbitTemplate;
        this.rabbitMqProperties = rabbitMqProperties;
    }

    /** {@inheritDoc} */
    @Override
    public <T> void publish(String routingKey, RealtimeEvent<T> event) {
        rabbitTemplate.convertAndSend(rabbitMqProperties.realtime().exchange(), routingKey, event);
    }
}
