package com.hoandev.pinedrink.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.dto.request.Report.CreateReportJobRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.ProductReportRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.ReportType;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.ReportExportService;
import com.hoandev.pinedrink.service.ReportJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API xuất báo cáo sản phẩm, cùng quy tắc trực tiếp hoặc chạy nền với báo cáo bán hàng. */
@RestController
@RequestMapping("/api/v1/reports/products")
@RequiredArgsConstructor
public class ProductReportController {

    private final ReportExportService reportExportService;
    private final ReportJobService reportJobService;
    private final ObjectMapper objectMapper;

    /**
     * Trả tệp khi số sản phẩm dưới ngưỡng, hoặc trả thông tin tiến trình sau khi tạo job.
     *
     * @param request bộ lọc báo cáo
     * @param principal danh tính đã xác thực của người thao tác
     * @return phản hồi 200 kèm tệp PDF, hoặc 202 kèm tiến trình
     */
    @PostMapping("/export")
    @PreAuthorize("hasAuthority('PERM_REPORT_CREATE')")
    public ResponseEntity<?> export(
            @RequestBody ProductReportRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        var file = reportExportService.exportProductCatalogIfSmall(request);
        if (file.isPresent()) {
            return ReportFileResponse.of(file.get());
        }

        var jobRequest = new CreateReportJobRequest();
        jobRequest.setReportType(ReportType.PRODUCT_CATALOG);
        jobRequest.setFileFormat(ReportFileFormat.PDF);
        jobRequest.setFilters(objectMapper.valueToTree(request).toString());
        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(BaseResponse.success(reportJobService.createJob(jobRequest, principal.getId())));
    }
}
