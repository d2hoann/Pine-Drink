package com.hoandev.pinedrink.entity.dto.report;

import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sản phẩm bán chạy trong khoảng ngày.
 *
 * @param rows các sản phẩm theo thứ hạng
 * @param totalQuantity số lượng bán của mọi sản phẩm, kể cả sản phẩm ngoài danh sách
 * @param totalRevenue tiền hàng của mọi sản phẩm, kể cả sản phẩm ngoài danh sách
 */
public record BestSellerReportDto(List<Row> rows, long totalQuantity, BigDecimal totalRevenue) {

    /** Một sản phẩm trong bảng xếp hạng. */
    @Value
    public static class Row {
        int rank;
        String productCode;
        String productName;
        String categoryName;
        long orders;
        long quantity;
        BigDecimal revenue;
        /** Tỷ trọng tiền hàng so với mọi sản phẩm, tính theo phần trăm. */
        BigDecimal revenueShare;
    }
}
