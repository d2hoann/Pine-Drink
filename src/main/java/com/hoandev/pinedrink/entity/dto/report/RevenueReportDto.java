package com.hoandev.pinedrink.entity.dto.report;

import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * Doanh thu theo chi nhánh và thời gian.
 *
 * @param rows các dòng theo thứ tự thời gian
 * @param total tổng của mọi dòng
 */
public record RevenueReportDto(List<Row> rows, Row total) {

    /** Một dòng doanh thu, giữ số tiền ở kiểu số cho Excel. */
    @Value
    public static class Row {
        String period;
        String branchCode;
        String branchName;
        long orders;
        BigDecimal goodsAmount;
        BigDecimal discountAmount;
        BigDecimal deliveryFee;
        BigDecimal revenue;
        BigDecimal averageOrderValue;
    }
}
