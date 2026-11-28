package com.hoandev.pinedrink.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.request.Report.CreateReportJobRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportFilters;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.ReportType;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.ReportJobService;
import com.hoandev.pinedrink.service.SalesDetailReportService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/** API xem trước và kết xuất bảng kê chi tiết bán hàng. */
@RestController
@RequestMapping("/api/v1/reports/sales-detail")
public class SalesReportController {
    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final SalesDetailReportService salesDetailReportService;
    private final ReportJobService reportJobService;
    private final ObjectMapper objectMapper;

    /** Khởi tạo API xem trước, kết xuất và tạo tiến trình báo cáo. */
    public SalesReportController(
            SalesDetailReportService salesDetailReportService,
            ReportJobService reportJobService,
            ObjectMapper objectMapper) {
        this.salesDetailReportService = salesDetailReportService;
        this.reportJobService = reportJobService;
        this.objectMapper = objectMapper;
    }

    /** Trả một trang dữ liệu xem trước theo bộ lọc đã chọn. */
    @PostMapping("/preview")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<PageResponse<SalesDetailReportResult>>> preview(
            @Valid @RequestBody SalesDetailReportRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(BaseResponse.success(
                salesDetailReportService.preview(request, page, size),
                "Đã tải dữ liệu xem trước"));
    }

    /** Trả tệp khi dữ liệu dưới ngưỡng, hoặc trả thông tin tiến trình sau khi tạo job. */
    @PostMapping("/export")
    @PreAuthorize("hasAuthority('PERM_REPORT_CREATE')")
    public ResponseEntity<?> export(
            @Valid @RequestBody SalesDetailReportRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        var file = salesDetailReportService.exportIfSmall(request);
        if (file.isPresent()) {
            return download(file.get());
        }

        var filters = new SalesDetailReportFilters(request.getFromDate(), request.getToDate(), request.getProductId());
        var jobRequest = new CreateReportJobRequest();
        jobRequest.setBranchId(request.getBranchId());
        jobRequest.setReportType(ReportType.SALES_DETAIL);
        jobRequest.setFileFormat(request.getFileFormat());
        jobRequest.setFilters(objectMapper.valueToTree(filters).toString());

        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(BaseResponse.success(reportJobService.createJob(jobRequest, principal.getId())));
    }

    private ResponseEntity<byte[]> download(GeneratedReportFile file) {
        MediaType mediaType = file.format() == ReportFileFormat.PDF ? MediaType.APPLICATION_PDF : XLSX_MEDIA_TYPE;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(file.content());
    }
}
