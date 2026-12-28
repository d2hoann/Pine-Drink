package com.hoandev.pinedrink.entity.enums;

/** Tình trạng thanh toán của một bảng lương. */
public enum PayrollPaymentStatus {
    /** Chưa trả khoản nào. */
    UNPAID,
    /** Đã trả một phần. */
    PARTIAL,
    /** Đã trả đủ. */
    PAID
}
