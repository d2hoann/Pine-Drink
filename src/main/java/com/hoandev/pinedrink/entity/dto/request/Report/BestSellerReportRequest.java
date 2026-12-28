package com.hoandev.pinedrink.entity.dto.request.Report;

import com.hoandev.pinedrink.entity.enums.BestSellerSort;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Bộ lọc báo cáo sản phẩm bán chạy.
 *
 * @param branchId chi nhánh cần xem, rỗng nghĩa là mọi chi nhánh được cấp
 * @param fromDate ngày bắt đầu
 * @param toDate ngày kết thúc
 * @param sortBy tiêu chí xếp hạng
 * @param limit số sản phẩm tối đa
 * @param fileFormat định dạng tệp khi xuất
 */
public record BestSellerReportRequest(
        String branchId,
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate,
        @NotNull BestSellerSort sortBy,
        @Min(1) @Max(100) int limit,
        @NotNull ReportFileFormat fileFormat) {
}
