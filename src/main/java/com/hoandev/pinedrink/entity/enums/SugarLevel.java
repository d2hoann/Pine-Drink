package com.hoandev.pinedrink.entity.enums;

/** Các mức Sugar có thể chọn. */
public enum SugarLevel implements BaseEnum {
    /** Giá trị Sugar Level mang mã {@code NORMAL}. */
    NORMAL("NORMAL"),
    /** Giá trị Sugar Level mang mã {@code LESS}. */
    LESS("LESS"),
    /** Giá trị Sugar Level mang mã {@code HALF}. */
    HALF("HALF"),
    /** Giá trị Sugar Level mang mã {@code FREE}. */
    FREE("FREE"),
    /** Giá trị Sugar Level mang mã {@code EXTRA}. */
    EXTRA("EXTRA");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    SugarLevel(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
