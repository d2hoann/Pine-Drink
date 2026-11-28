package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của Entity. */
public enum EntityStatus implements BaseEnum {
    /** Đang hoạt động. */
    ACTIVE("ACTIVE"),
    /** Đã ngừng hoạt động. */
    INACTIVE("INACTIVE"),
    /** Giá trị trạng thái Entity mang mã {@code DELETED}. */
    DELETED("DELETED");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    EntityStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
