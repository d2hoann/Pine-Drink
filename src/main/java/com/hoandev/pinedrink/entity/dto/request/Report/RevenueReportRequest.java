package com.hoandev.pinedrink.entity.dto.request.Report;

import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.RevenueGrouping;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Bộ lọc báo cáo doanh thu theo chi nhánh.
 *
 * @param branchId chi nhánh cần xem, rỗng nghĩa là mọi chi nhánh được cấp
 * @param fromDate ngày bắt đầu
 * @param toDate ngày kết thúc
 * @param groupBy cách gộp theo thời gian
 * @param fileFormat định dạng tệp khi xuất
 */
public record RevenueReportRequest(
        String branchId,
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate,
        @NotNull RevenueGrouping groupBy,
        @NotNull ReportFileFormat fileFormat) {
}
