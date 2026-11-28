package com.hoandev.pinedrink.entity.enums;

/** Các loại Loyalty giao dịch được sử dụng trong nghiệp vụ. */
public enum LoyaltyTransactionType implements BaseEnum {
    /** Giá trị Loyalty giao dịch loại mang mã {@code EARN}. */
    EARN("EARN"),
    /** Giá trị Loyalty giao dịch loại mang mã {@code REDEEM}. */
    REDEEM("REDEEM"),
    /** Giá trị Loyalty giao dịch loại mang mã {@code ADJUST}. */
    ADJUST("ADJUST"),
    /** Hết hạn đơn. */
    EXPIRE("EXPIRE");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    LoyaltyTransactionType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
