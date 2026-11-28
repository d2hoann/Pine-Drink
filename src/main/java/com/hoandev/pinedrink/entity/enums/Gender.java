package com.hoandev.pinedrink.entity.enums;

/** Các lựa chọn giới tính trong hồ sơ khách hàng. */
public enum Gender implements BaseEnum {
    /** Giá trị Gender mang mã {@code MALE}. */
    MALE("MALE"),
    /** Giá trị Gender mang mã {@code FEMALE}. */
    FEMALE("FEMALE"),
    /** Giá trị Gender mang mã {@code OTHER}. */
    OTHER("OTHER");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    Gender(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
