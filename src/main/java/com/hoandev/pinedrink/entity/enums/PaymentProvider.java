package com.hoandev.pinedrink.entity.enums;

/** Nhà cung cấp xử lý yêu cầu thanh toán. */
public enum PaymentProvider implements BaseEnum {
    /** Thanh toán bằng tiền mặt. */
    CASH("CASH"),
    /** Thanh toán qua MoMo. */
    MOMO("MOMO"),
    /** Giá trị thanh toán nhà cung cấp mang mã {@code VNPAY}. */
    VNPAY("VNPAY"),
    /** Thanh toán bằng chuyển khoản. */
    BANK_TRANSFER("BANK_TRANSFER"),
    /** Giá trị thanh toán nhà cung cấp mang mã {@code VNPAY_QR}. */
    VNPAY_QR("VNPAY_QR");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    PaymentProvider(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
