package com.hoandev.pinedrink.entity.enums;

/** Kênh dùng để gửi thông báo đến người nhận. */
public enum NotificationChannel implements BaseEnum {
    /** Giá trị thông báo Channel mang mã {@code IN_APP}. */
    IN_APP("IN_APP"),
    /** Kênh gửi email. */
    EMAIL("EMAIL"),
    /** Kênh gửi tin nhắn SMS. */
    SMS("SMS"),
    /** Giá trị thông báo Channel mang mã {@code PUSH}. */
    PUSH("PUSH");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    NotificationChannel(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
