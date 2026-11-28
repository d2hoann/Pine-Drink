package com.hoandev.pinedrink.entity.enums;

/** Các trạng thái của yêu cầu xuất báo cáo. */
public enum ExportRequestStatus implements BaseEnum {
    /** Đang chờ xử lý. */
    PENDING("PENDING"),
    /** Giá trị trạng thái yêu cầu xuất báo cáo mang mã {@code RUNNING}. */
    RUNNING("RUNNING"),
    /** Đã xử lý. */
    DONE("DONE"),
    /** Xử lý thất bại. */
    FAILED("FAILED"),
    /** Đã hủy. */
    CANCELLED("CANCELLED");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    ExportRequestStatus(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
