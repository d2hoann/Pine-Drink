package com.hoandev.pinedrink.entity.enums;

/** Các loại báo cáo được sử dụng trong nghiệp vụ. */
public enum ReportType implements BaseEnum {
    /** Danh mục hàng bán. */
    PRODUCT_CATALOG("PRODUCT_CATALOG"),
    /** Bảng kê chi tiết các mặt hàng thuộc đơn đã hoàn tất. */
    SALES_DETAIL("SALES_DETAIL");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    ReportType(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
