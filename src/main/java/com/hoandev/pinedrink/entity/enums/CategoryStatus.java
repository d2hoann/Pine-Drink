package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của danh mục sản phẩm. */
public enum CategoryStatus implements BaseEnum {
    /** Đang hoạt động. */
    ACTIVE("ACTIVE"),
    /** Đã ngừng hoạt động. */
    INACTIVE("INACTIVE");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    CategoryStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
