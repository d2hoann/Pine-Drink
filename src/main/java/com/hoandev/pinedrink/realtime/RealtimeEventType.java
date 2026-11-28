package com.hoandev.pinedrink.realtime;
/**
 * Mã loại sự kiện gửi qua kênh thời gian thực.
 */
public final class RealtimeEventType {
    /** Sự kiện khi một đơn hàng được tạo. */
    public static final String ORDER_CREATED = "ORDER_CREATED";
    /** Sự kiện khi trạng thái đơn hàng thay đổi. */
    public static final String ORDER_STATUS_CHANGED = "ORDER_STATUS_CHANGED";
    /** Sự kiện khi một tin nhắn được gửi. */
    public static final String CHAT_MESSAGE_SENT = "CHAT_MESSAGE_SENT";
    /** Sự kiện khi một cuộc trò chuyện được tạo. */
    public static final String CHAT_ROOM_CREATED = "CHAT_ROOM_CREATED";

    /** Ngăn việc khởi tạo trực tiếp lớp tiện ích. */
    private RealtimeEventType() {
    }
}
