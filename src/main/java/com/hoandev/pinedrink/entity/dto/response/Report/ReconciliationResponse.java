package com.hoandev.pinedrink.entity.dto.response.Report;

import com.hoandev.pinedrink.entity.CashClosing;
import com.hoandev.pinedrink.repository.result.ReconciliationTotal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Tổng giao dịch hiện tại và phiếu đã lưu cùng ngày. */
public record ReconciliationResponse(List<ReconciliationTotal> totals, String basisToken, Closing closing,
                                     boolean transactionsChanged) {
    /** Chi nhánh được phép xem và các thao tác hiện có. */
    public record BranchOption(String id, String code, String name, boolean canSubmit, boolean canApprove) {
    }

    /** Số liệu và thông tin gửi duyệt, phê duyệt của phiếu. */
    public record Closing(
            String id, LocalDate businessDate, String status, Long version, BigDecimal openingCash,
            List<CashClosing.Channel> channels, String note, String submittedBy, LocalDateTime submittedAt,
            String approvedBy, LocalDateTime approvedAt) {
    }
}
