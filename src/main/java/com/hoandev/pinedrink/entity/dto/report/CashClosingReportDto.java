package com.hoandev.pinedrink.entity.dto.report;

import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/** Dữ liệu biên bản chốt quỹ đưa vào mẫu Jasper. */
public record CashClosingReportDto(String branchName, String dateRange, List<Row> rows) {
    /** Một dòng chốt quỹ theo ngày và kênh, giữ số tiền ở kiểu số cho Excel. */
    @Value
    public static class Row {
        String businessDate;
        String channel;
        BigDecimal openingCash;
        BigDecimal paidAmount;
        BigDecimal expectedAmount;
        BigDecimal actualAmount;
        BigDecimal difference;
        String submittedBy;
        String approvedBy;
        String approvedAt;
        String note;
    }
}
