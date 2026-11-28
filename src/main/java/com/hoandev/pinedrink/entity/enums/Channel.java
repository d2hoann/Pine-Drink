package com.hoandev.pinedrink.entity.enums;

/** Kênh phát sinh dữ liệu được ghi nhận trong hệ thống. */
public enum Channel implements BaseEnum {
    /** Giá trị Channel mang mã {@code WEB}. */
    WEB("WEB"),
    /** Giá trị Channel mang mã {@code MOBILE}. */
    MOBILE("MOBILE");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    Channel(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
