package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của Outbox. */
public enum OutboxStatus implements BaseEnum {
    /** Đang chờ xử lý. */
    PENDING("PENDING"),
    /** Đang xử lý. */
    PROCESSING("PROCESSING"),
    /** Giá trị trạng thái Outbox mang mã {@code PUBLISHED}. */
    PUBLISHED("PUBLISHED"),
    /** Xử lý thất bại. */
    FAILED("FAILED");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    OutboxStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
