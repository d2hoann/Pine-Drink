package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của thông báo. */
public enum NotificationStatus implements BaseEnum {
    /** Giá trị trạng thái thông báo mang mã {@code UNREAD}. */
    UNREAD("UNREAD"),
    /** Giá trị trạng thái thông báo mang mã {@code READ}. */
    READ("READ");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    NotificationStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
