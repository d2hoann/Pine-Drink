package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của thanh toán. */
public enum PaymentStatus implements BaseEnum {
    /** Chưa thanh toán. */
    UNPAID("UNPAID"),
    /** Đã thanh toán. */
    PAID("PAID"),
    /** Đã hoàn tiền. */
    REFUNDED("REFUNDED"),
    /** Xử lý thất bại. */
    FAILED("FAILED"),
    /** Giá trị trạng thái thanh toán mang mã {@code PARTIALLY_PAID}. */
    PARTIALLY_PAID("PARTIALLY_PAID");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    PaymentStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
