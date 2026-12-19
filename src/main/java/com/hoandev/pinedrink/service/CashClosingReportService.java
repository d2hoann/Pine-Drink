package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.request.Report.CashClosingExportRequest;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;

/** Kết xuất số liệu đã duyệt của phiếu chốt quỹ. */
public interface CashClosingReportService {
    ExportPlan planExport(String actor, CashClosingExportRequest request);

    void validateJobRequest(String actor, String branchId, String filters, ReportFileFormat format);

    GeneratedReportFile exportJob(String branchId, String filters, ReportFileFormat format);

    /** Kết xuất ngay nếu có tệp, hoặc dùng bộ lọc đã cố định để tạo tiến trình. */
    record ExportPlan(GeneratedReportFile file, String filters) {
    }
}
