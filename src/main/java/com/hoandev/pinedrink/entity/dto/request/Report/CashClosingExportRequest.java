package com.hoandev.pinedrink.entity.dto.request.Report;

import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Bộ lọc xuất biên bản hoặc bảng kê chốt quỹ theo ngày. */
public record CashClosingExportRequest(@NotBlank String branchId, @NotNull LocalDate fromDate,
                                       @NotNull LocalDate toDate, @NotNull ReportFileFormat fileFormat) {
    /** Giữ mốc phiếu đã duyệt tại thời điểm tạo báo cáo khi xử lý nền. */
    public record Filters(LocalDate fromDate, LocalDate toDate, LocalDateTime asOf) {
    }
}
