package com.hoandev.pinedrink.entity.enums;

/** Các loại Discount được sử dụng trong nghiệp vụ. */
public enum DiscountType implements BaseEnum {
    /** Giá trị kiểu tính giảm giá mang mã {@code PERCENTAGE}. */
    PERCENTAGE("PERCENTAGE"),
    /** Giảm theo số tiền cố định. */
    FIXED_AMOUNT("FIXED_AMOUNT");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    DiscountType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
