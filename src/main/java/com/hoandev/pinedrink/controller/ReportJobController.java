package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Report.CreateReportJobRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReportJobResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReportJobStatsResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReportOptionsResponse;
import com.hoandev.pinedrink.entity.enums.ExportRequestStatus;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.ReportType;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.ReportJobService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Cung cấp API tác vụ xuất báo cáo. */
@RestController
@RequestMapping("/api/v1/reports/jobs")
public class ReportJobController {
    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportJobService reportJobService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu tác vụ xuất báo cáo.
     *
     * @param reportJobService dịch vụ tác vụ xuất báo cáo được sử dụng
     */
    public ReportJobController(ReportJobService reportJobService) {
        this.reportJobService = reportJobService;
    }

    /**
     * Tạo tác vụ xuất báo cáo.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param request dữ liệu để tạo tác vụ xuất báo cáo
     * @return phản hồi HTTP chứa kết quả tác vụ xuất báo cáo
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PERM_REPORT_CREATE')")
    public ResponseEntity<BaseResponse<ReportJobResponse>> createJob(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateReportJobRequest request) {
        ReportJobResponse response = reportJobService.createJob(request, principal.getId());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(BaseResponse.success(response, "Report job created successfully"));
    }

    /**
     * Lấy Stats.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @return phản hồi HTTP chứa kết quả thống kê tác vụ xuất báo cáo
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<ReportJobStatsResponse>> getStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(BaseResponse.success(reportJobService.getStats(principal.getId()),
                "Report job stats retrieved successfully"));
    }

    /**
     * Lấy Options.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @return phản hồi HTTP chứa kết quả tùy chọn dùng để lọc báo cáo
     */
    @GetMapping("/options")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<ReportOptionsResponse>> getOptions(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(BaseResponse.success(reportJobService.getOptions(principal.getId()),
                "Report options retrieved successfully"));
    }

    /**
     * Lấy tác vụ xuất báo cáo.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param id định danh tác vụ xuất báo cáo
     * @return phản hồi HTTP chứa kết quả tác vụ xuất báo cáo
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<ReportJobResponse>> getJob(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.success(reportJobService.getJob(id, principal.getId())));
    }

    /**
     * Lấy Jobs.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param reportType loại báo cáo
     * @param fileFormat định dạng tệp
     * @param status trạng thái xử lý
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu tác vụ xuất báo cáo
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<PageResponse<ReportJobResponse>>> getJobs(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) ReportType reportType,
            @RequestParam(required = false) ReportFileFormat fileFormat,
            @RequestParam(required = false) ExportRequestStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(BaseResponse.success(reportJobService.getJobs(
                        principal.getId(), fromDate, toDate, reportType, fileFormat, status, pageable),
                "Report jobs retrieved successfully"));
    }

    /**
     * Lấy tệp đã được xuất của tác vụ báo cáo.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param id định danh tác vụ xuất báo cáo
     * @return phản hồi HTTP chứa tệp hoặc tài nguyên yêu cầu
     */
    @GetMapping("/{id}/download")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<Resource> download(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Resource resource = reportJobService.download(id, principal.getId());
        String filename = resource.getFilename() == null ? "report.pdf" : resource.getFilename();
        MediaType mediaType = filename.toLowerCase().endsWith(".xlsx") ? XLSX_MEDIA_TYPE : MediaType.APPLICATION_PDF;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(resource);
    }
}
