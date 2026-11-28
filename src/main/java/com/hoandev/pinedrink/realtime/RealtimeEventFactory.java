package com.hoandev.pinedrink.realtime;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
/**
 * Factory for creating realtime events.
 * class chuyên tạo RealtimeEvent chuẩn, để các service khác không phải tự set từng field lặp đi lặp lại.
 */
@Component
public class RealtimeEventFactory {

    /**
     * Tạo sự kiện thời gian thực sự kiện Factory.
     *
     * @param <T> kiểu của dữ liệu được xử lý
     * @param type loại
     * @param actorId định danh tài khoản thực hiện
     * @param targetType loại đối tượng đích
     * @param targetId định danh đối tượng đích
     * @param payload nội dung thông điệp
     * @return sự kiện thời gian thực sự kiện Factory
     */
    public <T> RealtimeEvent<T> create(String type, String actorId,
                                       String targetType, String targetId, T payload) {
        RealtimeEvent<T> event = new RealtimeEvent<>();
        event.setEventId(UUID.randomUUID().toString());
        event.setType(type);
        event.setVersion(1);
        event.setActorId(actorId);
        event.setTargetType(targetType);
        event.setTargetId(targetId);
        event.setPayload(payload);
        event.setOccurredAt(Instant.now());
        return event;
    }
}
