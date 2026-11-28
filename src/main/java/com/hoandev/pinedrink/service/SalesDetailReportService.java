package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;

import java.util.Optional;

/** Nghiệp vụ bảng kê chi tiết bán hàng dùng chung cho HTTP và queue. */
public interface SalesDetailReportService {

    /**
     * Lấy một trang dữ liệu xem trước trong phạm vi chi nhánh được phép.
     *
     * @param request bộ lọc báo cáo
     * @param page chỉ số trang từ 0
     * @param size số dòng mỗi trang
     * @return trang dữ liệu xem trước
     */
    PageResponse<SalesDetailReportResult> preview(SalesDetailReportRequest request, int page, int size);

    /**
     * Tạo tệp đồng bộ nếu số dòng khớp bộ lọc dưới ngưỡng xử lý nền.
     *
     * @param request bộ lọc và định dạng báo cáo
     * @return tệp đã tạo, hoặc rỗng khi cần chuyển việc sang queue
     */
    Optional<GeneratedReportFile> exportIfSmall(SalesDetailReportRequest request);

    /**
     * Kiểm tra bộ lọc và quyền chi nhánh trước khi lưu job.
     *
     * @param branchId chi nhánh của job
     * @param filters bộ lọc JSON
     * @param format định dạng đầu ra
     */
    void validateJobRequest(String branchId, String filters, ReportFileFormat format);

    /**
     * Tạo tệp từ job đã được kiểm tra quyền khi khởi tạo.
     *
     * @param branchId chi nhánh của job
     * @param filters bộ lọc JSON đã lưu
     * @param format định dạng đầu ra
     * @return tệp báo cáo đã tạo
     */
    GeneratedReportFile exportJob(String branchId, String filters, ReportFileFormat format);
}
