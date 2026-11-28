package com.hoandev.pinedrink.realtime;
/**
 * Interface for publishing realtime events.
 * là interface cho phép các service khác bắn event realtime vào hệ thống.
 */
public interface RealtimeEventPublisher {
    /**
     * Gửi sự kiện  đến đích thời gian thực tương ứng.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param routingKey khóa dùng để định tuyến thông điệp
     * @param event sự kiện
     */
    <T> void publish(String routingKey, RealtimeEvent<T> event);
}
