package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của Idempotency. */
public enum IdempotencyStatus implements BaseEnum {
    /** Đang xử lý. */
    PROCESSING("PROCESSING"),
    /** Đã hoàn tất. */
    COMPLETED("COMPLETED"),
    /** Xử lý thất bại. */
    FAILED("FAILED");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    IdempotencyStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
