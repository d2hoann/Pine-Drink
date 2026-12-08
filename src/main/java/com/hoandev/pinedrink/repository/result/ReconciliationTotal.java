package com.hoandev.pinedrink.repository.result;

import java.math.BigDecimal;

/** Tổng giao dịch đã thanh toán trong ngày theo kênh. */
public record ReconciliationTotal(String channel, Long transactionCount, BigDecimal paidAmount) {
}
