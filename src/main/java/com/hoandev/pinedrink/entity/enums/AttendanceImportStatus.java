package com.hoandev.pinedrink.entity.enums;

/** Kết quả đối chiếu từng dòng khi nhập bảng chấm công. */
public enum AttendanceImportStatus {
    /** Giá trị trạng thái kết quả nhập bảng chấm công Excel mang mã {@code NEW}. */
    NEW,
    /** Dòng dữ liệu trùng. */
    DUPLICATE,
    /** Lỗi API. */
    ERROR
}
