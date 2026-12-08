package com.hoandev.pinedrink.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Kênh nhận tiền được đối soát độc lập tại chi nhánh. */
@Getter
@RequiredArgsConstructor
public enum ReconciliationChannel {
    CASH("Tiền mặt tại quầy"),
    BANK_TRANSFER("Chuyển khoản"),
    MOMO("MoMo"),
    COD("Thu hộ khi giao hàng"),
    VNPAY("VNPay"),
    OTHER("Kênh khác");

    private final String label;
}
