package com.hoandev.pinedrink.repository.result;

import lombok.Getter;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/** Một dòng dữ liệu của bảng kê chi tiết bán hàng. */
@Getter
public class SalesDetailReportResult {
    private final String orderCode;
    private final LocalDateTime completedAt;
    private final String branchCode;
    private final String branchName;
    private final String productCode;
    private final String productName;
    private final String variantName;
    private final Integer quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;
    private final String orderType;
    private final String paymentMethod;
    private final String customerName;
    private final Long totalRows;
    private final BigDecimal reportTotal;

    /** Tổng giảm giá của các đơn, rỗng khi lọc theo sản phẩm. */
    private final BigDecimal discountTotal;

    /** Tổng phí giao hàng của các đơn, rỗng khi lọc theo sản phẩm. */
    private final BigDecimal deliveryTotal;

    /** Tổng tiền thực thu của các đơn, rỗng khi lọc theo sản phẩm. */
    private final BigDecimal netTotal;

    /**
     * Khởi tạo một dòng từ kết quả của {@code sp_report_sales_detail}.
     */
    public SalesDetailReportResult(
            String orderCode,
            LocalDateTime completedAt,
            String branchCode,
            String branchName,
            String productCode,
            String productName,
            String variantName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            String orderType,
            String paymentMethod,
            String customerName,
            Long totalRows,
            BigDecimal reportTotal,
            BigDecimal discountTotal,
            BigDecimal deliveryTotal,
            BigDecimal netTotal) {
        this.orderCode = orderCode;
        this.completedAt = completedAt;
        this.branchCode = branchCode;
        this.branchName = branchName;
        this.productCode = productCode;
        this.productName = productName;
        this.variantName = variantName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
        this.orderType = orderType;
        this.paymentMethod = paymentMethod;
        this.customerName = customerName;
        this.totalRows = totalRows;
        this.reportTotal = reportTotal;
        this.discountTotal = discountTotal;
        this.deliveryTotal = deliveryTotal;
        this.netTotal = netTotal;
    }

    /** Jasper dùng kiểu Date để giữ đúng kiểu ô ngày giờ khi xuất Excel. */
    public Timestamp getCompletedAtValue() {
        return completedAt == null ? null : Timestamp.valueOf(completedAt);
    }
}
