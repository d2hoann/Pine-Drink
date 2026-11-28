package com.hoandev.pinedrink.entity.enums;

/** Các loại đơn hàng được sử dụng trong nghiệp vụ. */
public enum OrderType implements BaseEnum {
    /** Khách đến nhận tại chi nhánh. */
    PICKUP("PICKUP"),
    /** Giao hàng đến địa chỉ của khách. */
    DELIVERY("DELIVERY");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    OrderType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
