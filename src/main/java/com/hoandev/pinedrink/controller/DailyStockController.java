package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.DailyStock.SetDailyStockQuotaRequest;
import com.hoandev.pinedrink.entity.dto.request.DailyStock.CopyDailyStockQuotaRequest;
import com.hoandev.pinedrink.entity.dto.request.DailyStock.UpdateDailyStockQuotaRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.DailyStock.CopyDailyStockQuotaResponse;
import com.hoandev.pinedrink.entity.dto.response.DailyStock.DailyStockLogResponse;
import com.hoandev.pinedrink.entity.dto.response.DailyStock.DailyStockResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.service.BranchVariantDailyStockService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Cung cấp API hạn mức bán trong ngày. */
@RestController
@RequestMapping("/api/v1")
@Slf4j
public class DailyStockController {
    private final BranchVariantDailyStockService dailyStockService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu hạn mức bán trong ngày.
     *
     * @param dailyStockService dịch vụ hạn mức bán theo ngày của biến thể tại chi nhánh được sử dụng
     */
    public DailyStockController(BranchVariantDailyStockService dailyStockService) {
        this.dailyStockService = dailyStockService;
    }

    /**
     * Lấy By chi nhánh And ngày.
     *
     * @param branchId định danh chi nhánh
     * @param date ngày cần xử lý
     * @return phản hồi HTTP chứa danh sách hạn mức bán trong ngày
     */
    @GetMapping("/admin/daily-stocks")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_VIEW')")
    public ResponseEntity<BaseResponse<List<DailyStockResponse>>> getByBranchAndDate(
            @RequestParam String branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate stockDate = date == null ? LocalDate.now() : date;
        return ResponseEntity.ok(BaseResponse.success(
                dailyStockService.getByBranchAndDate(branchId, stockDate),
                "Daily stocks retrieved successfully"));
    }

    /**
     * Lấy Public By chi nhánh And ngày.
     *
     * @param branchId định danh chi nhánh
     * @param date ngày cần xử lý
     * @return phản hồi HTTP chứa danh sách hạn mức bán trong ngày
     */
    @GetMapping("/branches/{branchId}/daily-stocks")
    public ResponseEntity<BaseResponse<List<DailyStockResponse>>> getPublicByBranchAndDate(
            @PathVariable String branchId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate stockDate = date == null ? LocalDate.now() : date;
        List<DailyStockResponse> response = dailyStockService.getPublicByBranchAndDate(branchId, stockDate);
        return ResponseEntity.ok(BaseResponse.success(response, "Daily stock availability retrieved successfully"));
    }

    /**
     * Lấy chi tiết hạn mức bán trong ngày theo định danh.
     *
     * @param id định danh hạn mức bán trong ngày
     * @return phản hồi HTTP chứa kết quả hạn mức bán trong ngày
     */
    @GetMapping("/admin/daily-stocks/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_VIEW')")
    public ResponseEntity<BaseResponse<DailyStockResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.success(dailyStockService.getById(id), "Daily stock retrieved successfully"));
    }

    /**
     * Thiết lập Quota.
     *
     * @param request dữ liệu để đặt hạn mức bán trong ngày
     * @return phản hồi HTTP chứa kết quả hạn mức bán trong ngày
     */
    @PostMapping("/admin/daily-stocks")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<DailyStockResponse>> setQuota(@Valid @RequestBody SetDailyStockQuotaRequest request) {
        DailyStockResponse response = dailyStockService.setQuota(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(BaseResponse.success(response, "Daily stock quota saved successfully"));
    }

    /**
     * Cập nhật Quota.
     *
     * @param id định danh hạn mức bán trong ngày
     * @param request dữ liệu để cập nhật hạn mức bán trong ngày
     * @return phản hồi HTTP chứa kết quả hạn mức bán trong ngày
     */
    @PatchMapping("/admin/daily-stocks/{id}/quota")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<DailyStockResponse>> updateQuota(
            @PathVariable String id,
            @Valid @RequestBody UpdateDailyStockQuotaRequest request) {
        return ResponseEntity.ok(BaseResponse.success(dailyStockService.updateQuota(id, request), "Daily stock quota updated successfully"));
    }

    /**
     * Sao chép hạn mức biến thể giữa các ngày theo phạm vi của yêu cầu.
     *
     * @param request dữ liệu để sao chép hạn mức bán trong ngày
     * @return phản hồi HTTP chứa kết quả hạn mức bán trong ngày
     */
    @PostMapping("/admin/daily-stocks/copy")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<CopyDailyStockQuotaResponse>> copyQuota(@Valid @RequestBody CopyDailyStockQuotaRequest request) {
        return ResponseEntity.ok(BaseResponse.success(dailyStockService.copyQuota(request), "Daily stock quota copied successfully"));
    }

    /**
     * Lấy nhật ký.
     *
     * @param id định danh nhật ký thay đổi hạn mức bán
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu nhật ký thay đổi hạn mức bán
     */
    @GetMapping("/admin/daily-stocks/{id}/logs")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_VIEW')")
    public ResponseEntity<BaseResponse<PageResponse<DailyStockLogResponse>>> getLogs(
            @PathVariable String id,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(BaseResponse.success(dailyStockService.getLogs(id, pageable), "Daily stock logs retrieved successfully"));
    }

    /**
     * Lấy nhật ký By đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu nhật ký thay đổi hạn mức bán
     */
    @GetMapping("/admin/daily-stocks/logs")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_VIEW')")
    public ResponseEntity<BaseResponse<PageResponse<DailyStockLogResponse>>> getLogsByOrder(
            @RequestParam String orderId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(BaseResponse.success(dailyStockService.getLogsByOrder(orderId, pageable), "Daily stock logs retrieved successfully"));
    }
}
