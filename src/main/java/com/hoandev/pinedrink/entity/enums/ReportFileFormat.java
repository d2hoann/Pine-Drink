package com.hoandev.pinedrink.entity.enums;

/** Định dạng tệp đầu ra được hỗ trợ khi xuất báo cáo. */
public enum ReportFileFormat implements BaseEnum {
    /** Tệp bảng tính Excel dạng XLSX. */
    XLSX("XLSX"),
    /** Tệp dữ liệu dạng CSV. */
    CSV("CSV"),
    /** Tệp báo cáo dạng PDF. */
    PDF("PDF");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    ReportFileFormat(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
