package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của sản phẩm. */
public enum ProductStatus implements BaseEnum {
    /** Đang hoạt động. */
    ACTIVE("ACTIVE"),
    /** Đã ngừng hoạt động. */
    INACTIVE("INACTIVE"),
    /** Giá trị trạng thái sản phẩm mang mã {@code OUT_OF_STOCK}. */
    OUT_OF_STOCK("OUT_OF_STOCK");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    ProductStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
