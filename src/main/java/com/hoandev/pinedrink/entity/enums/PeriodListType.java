package com.hoandev.pinedrink.entity.enums;

/** Loại danh sách bảng theo tháng trong phân hệ chấm công và tiền lương. */
public enum PeriodListType {
    /** Các bảng chấm công. */
    ATTENDANCE,
    /** Các bảng lương đã lập. */
    PAYROLL,
    /** Các bảng lương đã xác nhận, dùng để theo dõi thanh toán. */
    PAYMENT,
    /** Các kỳ đã chốt công nhưng chưa lập bảng lương. */
    PAYROLL_PENDING
}
