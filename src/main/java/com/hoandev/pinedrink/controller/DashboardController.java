package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.DashboardDataResponse;
import com.hoandev.pinedrink.service.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** Cung cấp API bảng điều khiển kinh doanh. */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu bảng điều khiển kinh doanh.
     *
     * @param dashboardService dịch vụ bảng điều khiển kinh doanh được sử dụng
     */
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Lấy All dữ liệu.
     *
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param branchId định danh chi nhánh
     * @param limit số kết quả tối đa
     * @return phản hồi HTTP chứa kết quả dữ liệu tổng hợp trên bảng điều khiển
     */
    @GetMapping("/getAllData")
    @PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<BaseResponse<DashboardDataResponse>> getAllData(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String branchId,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(BaseResponse.success(
                dashboardService.getAllData(fromDate, toDate, branchId, limit),
                "Dashboard data retrieved successfully"));
    }
}
