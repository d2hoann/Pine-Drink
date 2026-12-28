package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.report.BestSellerReportDto;
import com.hoandev.pinedrink.entity.dto.report.RevenueReportDto;
import com.hoandev.pinedrink.entity.dto.request.Report.BestSellerReportRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.RevenueReportRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.service.SalesStatisticsReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API báo cáo doanh thu theo chi nhánh và sản phẩm bán chạy. */
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class SalesStatisticsReportController {

    private final SalesStatisticsReportService reportService;

    /**
     * Xem trước doanh thu theo chi nhánh.
     *
     * @param request bộ lọc báo cáo
     * @return phản hồi HTTP chứa các dòng doanh thu
     */
    @PostMapping("/revenue/preview")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<RevenueReportDto>> previewRevenue(@Valid @RequestBody RevenueReportRequest request) {
        return ResponseEntity.ok(BaseResponse.success(reportService.revenue(request)));
    }

    /**
     * Xuất doanh thu theo chi nhánh.
     *
     * @param request bộ lọc và định dạng tệp
     * @return phản hồi HTTP chứa tệp báo cáo
     */
    @PostMapping("/revenue/export")
    @PreAuthorize("hasAuthority('PERM_REPORT_CREATE')")
    public ResponseEntity<byte[]> exportRevenue(@Valid @RequestBody RevenueReportRequest request) {
        return ReportFileResponse.of(reportService.exportRevenue(request));
    }

    /**
     * Xem trước sản phẩm bán chạy.
     *
     * @param request bộ lọc báo cáo
     * @return phản hồi HTTP chứa bảng xếp hạng
     */
    @PostMapping("/best-sellers/preview")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<BestSellerReportDto>> previewBestSellers(@Valid @RequestBody BestSellerReportRequest request) {
        return ResponseEntity.ok(BaseResponse.success(reportService.bestSellers(request)));
    }

    /**
     * Xuất sản phẩm bán chạy.
     *
     * @param request bộ lọc và định dạng tệp
     * @return phản hồi HTTP chứa tệp báo cáo
     */
    @PostMapping("/best-sellers/export")
    @PreAuthorize("hasAuthority('PERM_REPORT_CREATE')")
    public ResponseEntity<byte[]> exportBestSellers(@Valid @RequestBody BestSellerReportRequest request) {
        return ReportFileResponse.of(reportService.exportBestSellers(request));
    }
}
