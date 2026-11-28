package com.hoandev.pinedrink.entity.enums;

/** Các mức Ice có thể chọn. */
public enum IceLevel implements BaseEnum {
    /** Giá trị Ice Level mang mã {@code NORMAL}. */
    NORMAL("NORMAL"),
    /** Giá trị Ice Level mang mã {@code LESS}. */
    LESS("LESS"),
    /** Giá trị Ice Level mang mã {@code FREE}. */
    FREE("FREE"),
    /** Giá trị Ice Level mang mã {@code EXTRA}. */
    EXTRA("EXTRA");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    IceLevel(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
