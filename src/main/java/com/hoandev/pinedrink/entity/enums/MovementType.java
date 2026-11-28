package com.hoandev.pinedrink.entity.enums;

/** Các loại biến động tồn kho được sử dụng trong nghiệp vụ. */
public enum MovementType implements BaseEnum {
    /** Giá trị biến động tồn kho loại mang mã {@code INBOUND}. */
    INBOUND("INBOUND"),
    /** Giá trị biến động tồn kho loại mang mã {@code OUTBOUND}. */
    OUTBOUND("OUTBOUND"),
    /** Giá trị biến động tồn kho loại mang mã {@code ADJUSTMENT}. */
    ADJUSTMENT("ADJUSTMENT"),
    /** Giá trị biến động tồn kho loại mang mã {@code RETURN}. */
    RETURN("RETURN"),
    /** Giá trị biến động tồn kho loại mang mã {@code WRITE_OFF}. */
    WRITE_OFF("WRITE_OFF");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    MovementType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
