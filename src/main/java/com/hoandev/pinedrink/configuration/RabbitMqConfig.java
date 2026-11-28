package com.hoandev.pinedrink.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Khai báo exchange, queue, binding và bộ chuyển đổi thông điệp RabbitMQ. */
@Configuration
@EnableConfigurationProperties(RabbitMqProperties.class)
public class RabbitMqConfig {

    private final RabbitMqProperties properties;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param properties cấu hình của thành phần đang khởi tạo
     */
    public RabbitMqConfig(RabbitMqProperties properties) {
        this.properties = properties;
    }

    @Value("${app.rabbitmq.queue.geocoding:pine-drink.geocoding.queue}")
    private String geocodingQueueName;
    // 1. Topic Exchanges

    /**
     * Khai báo exchange định tuyến thông điệp sự kiện nghiệp vụ.
     *
     * @return exchange được khai báo với RabbitMQ
     */
    @Bean
    public TopicExchange domainEventExchange() {
        return new TopicExchange(properties.domainEvents().exchange());
    }

    /**
     * Khai báo exchange định tuyến thông điệp sự kiện thời gian thực sự kiện.
     *
     * @return exchange được khai báo với RabbitMQ
     */
    @Bean
    public TopicExchange realtimeEventExchange() {
        return new TopicExchange(properties.realtime().exchange(), true, false);
    }

    /**
     * Khai báo exchange định tuyến thông điệp email.
     *
     * @return exchange được khai báo với RabbitMQ
     */
    @Bean
    public TopicExchange emailExchange() {
        return new TopicExchange(properties.email().exchange());
    }

    /**
     * Khai báo exchange định tuyến thông điệp báo cáo.
     *
     * @return exchange được khai báo với RabbitMQ
     */
    @Bean
    public TopicExchange reportExchange() {
        return new TopicExchange(properties.report().exchange());
    }

    // 2. Domain Events — Queues & Bindings

    /**
     * Khai báo hàng đợi dùng cho sự kiện nghiệp vụ.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue domainEventQueue() {
        return QueueBuilder.durable(properties.domainEvents().queue())
                .build();
    }

    /**
     * Khai báo liên kết định tuyến sự kiện nghiệp vụ giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding domainEventBinding() {
        return BindingBuilder.bind(domainEventQueue())
                .to(domainEventExchange())
                .with(properties.domainEvents().routingKey());
    }

    /**
     * Khai báo hàng đợi dùng cho sự kiện thời gian thực thông báo.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue realtimeNotificationQueue() {
        return realtimeQueue(properties.realtime().notificationQueue());
    }

    /**
     * Khai báo hàng đợi dùng cho sự kiện thời gian thực Audit.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue realtimeAuditQueue() {
        return realtimeQueue(properties.realtime().auditQueue());
    }

    /**
     * Khai báo hàng đợi dùng cho sự kiện thời gian thực trò chuyện.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue realtimeChatQueue() {
        return realtimeQueue(properties.realtime().chatQueue());
    }

    /**
     * Khai báo hàng đợi dùng cho sự kiện thời gian thực Webhook.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue realtimeWebhookQueue() {
        return realtimeQueue(properties.realtime().webhookQueue());
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực thông báo đơn hàng giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeNotificationOrderBinding() {
        return BindingBuilder.bind(realtimeNotificationQueue()).to(realtimeEventExchange()).with("order.*");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực thông báo thanh toán giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeNotificationPaymentBinding() {
        return BindingBuilder.bind(realtimeNotificationQueue()).to(realtimeEventExchange()).with("payment.*");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực thông báo giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeNotificationBinding() {
        return BindingBuilder.bind(realtimeNotificationQueue()).to(realtimeEventExchange()).with("notification.*");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực Audit giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeAuditBinding() {
        return BindingBuilder.bind(realtimeAuditQueue()).to(realtimeEventExchange()).with("#");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực trò chuyện giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeChatBinding() {
        return BindingBuilder.bind(realtimeChatQueue()).to(realtimeEventExchange()).with("chat.*");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực Webhook đơn hàng giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeWebhookOrderBinding() {
        return BindingBuilder.bind(realtimeWebhookQueue()).to(realtimeEventExchange()).with("order.*");
    }

    /**
     * Khai báo liên kết định tuyến sự kiện thời gian thực Webhook thanh toán giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding realtimeWebhookPaymentBinding() {
        return BindingBuilder.bind(realtimeWebhookQueue()).to(realtimeEventExchange()).with("payment.*");
    }

    /**
     * Khai báo hàng đợi dùng cho chuyển đổi địa chỉ và tọa độ.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue geocodingQueue() {
        return QueueBuilder.durable(geocodingQueueName).build();
    }

    /**
     * Khai báo liên kết định tuyến chuyển đổi địa chỉ và tọa độ giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding geocodingBinding() {
        return BindingBuilder.bind(geocodingQueue())
                .to(domainEventExchange())
                .with(properties.domainEvents().routingKey());
    }

    // 3. Email — Queues & Bindings

    /**
     * Khai báo hàng đợi dùng cho email.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(properties.email().queue()).build();
    }

    /**
     * Khai báo liên kết định tuyến email giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue())
                .to(emailExchange())
                .with(properties.email().routingKey());
    }
    // 4. Report — Queues & Bindings
    // Khởi tạo object
    /**
     * Khai báo hàng đợi dùng cho báo cáo.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue reportQueue() {
        return QueueBuilder.durable(properties.report().queue()).build();
    }

    /**
     * Khai báo liên kết định tuyến báo cáo giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding reportBinding() {
        return BindingBuilder.bind(reportQueue())
                .to(reportExchange())
                .with(properties.report().routingKey());
    }

    // 5. Order Expiry — Delayed Message Exchange
    /**
     * Khai báo exchange định tuyến thông điệp đơn hàng hết hạn đơn.
     *
     * @return exchange được khai báo với RabbitMQ
     */
    @Bean
    public DirectExchange orderExpireExchange() {
        return ExchangeBuilder
                .directExchange(properties.orderExpiry().exchange())
                .delayed()
                .durable(true)
                .build();
    }

    /**
     * Khai báo hàng đợi dùng cho đơn hàng hết hạn đơn.
     *
     * @return hàng đợi được khai báo với RabbitMQ
     */
    @Bean
    public Queue orderExpireQueue() {
        return QueueBuilder.durable(properties.orderExpiry().queue()).build();
    }

    /**
     * Khai báo liên kết định tuyến đơn hàng hết hạn đơn giữa exchange và hàng đợi.
     *
     * @return liên kết định tuyến được đăng ký với RabbitMQ
     */
    @Bean
    public Binding orderExpireBinding() {
        return BindingBuilder.bind(orderExpireQueue())
                .to(orderExpireExchange())
                .with(properties.orderExpiry().routingKey());
    }

    // 6. Message Converter & RabbitTemplate
    // mục đích chuyển từ object thành json khi gửi message và ngược lại khi nhận message
    /**
     * Tạo bộ chuyển đổi dùng khi gửi và nhận thông điệp RabbitMQ.
     *
     * @return bộ chuyển đổi dùng khi gửi và nhận thông điệp RabbitMQ
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    // công cụ của spring để publish message tới RabitMq
    /**
     * Tạo RabbitTemplate để phát thông điệp qua RabbitMQ.
     *
     * @param connectionFactory factory cung cấp kết nối
     * @param messageConverter bộ tuần tự hóa nội dung thông điệp
     * @return RabbitTemplate để phát thông điệp qua RabbitMQ
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                          MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        template.setObservationEnabled(true);
        return template;
    }

    /**
     * Khai báo hàng đợi dùng cho sự kiện thời gian thực.
     *
     * @param name tên
     * @return hàng đợi được khai báo với RabbitMQ
     */
    private Queue realtimeQueue(String name) {
        return QueueBuilder.durable(name).build();
    }
}
