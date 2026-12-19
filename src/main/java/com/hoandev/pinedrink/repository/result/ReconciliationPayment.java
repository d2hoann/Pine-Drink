package com.hoandev.pinedrink.repository.result;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Giao dịch làm căn cứ đối soát. */
public record ReconciliationPayment(
        String id, String transactionCode, String orderCode, String paymentMethod,
        BigDecimal amount, LocalDateTime paidAt) {
}
