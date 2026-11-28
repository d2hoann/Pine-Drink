package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Branch.CreateBranchRequest;
import com.hoandev.pinedrink.entity.dto.request.Branch.UpdateBranchRequest;
import com.hoandev.pinedrink.entity.dto.request.Branch.UpdateBranchStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchOptionResponse;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchSummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.service.BranchService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Cung cấp API chi nhánh. */
@RestController
@RequestMapping("/api/v1/branches")
@Slf4j
public class BranchController {
    private final BranchService branchService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu chi nhánh.
     *
     * @param branchService dịch vụ chi nhánh được sử dụng
     */
    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    /**
     * Tạo chi nhánh.
     *
     * @param request dữ liệu để tạo chi nhánh
     * @return phản hồi HTTP chứa kết quả chi nhánh
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PERM_BRANCH_CREATE')")
    public ResponseEntity<BaseResponse<BranchResponse>> create(@Valid @RequestBody CreateBranchRequest request) {
        log.info("Creating branch");
        BranchResponse response = branchService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Branch created successfully"));
    }

    /**
     * Cập nhật chi nhánh.
     *
     * @param id định danh chi nhánh
     * @param request dữ liệu để cập nhật chi nhánh
     * @return phản hồi HTTP chứa kết quả chi nhánh
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BRANCH_UPDATE')")
    public ResponseEntity<BaseResponse<BranchResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateBranchRequest request) {
        log.info("Updating branch: id={}", id);
        BranchResponse response = branchService.update(id, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Branch updated successfully"));
    }

    /**
     * Cập nhật trạng thái của chi nhánh.
     *
     * @param id định danh chi nhánh
     * @param request dữ liệu để cập nhật trạng thái chi nhánh
     * @return phản hồi HTTP chứa kết quả chi nhánh
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('PERM_BRANCH_UPDATE')")
    public ResponseEntity<BaseResponse<BranchResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateBranchStatusRequest request) {
        log.info("Updating branch status: id={}, status={}", id, request.getStatus());
        BranchResponse response = branchService.updateStatus(id, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Branch status updated successfully"));
    }

    /**
     * Xóa chi nhánh theo định danh.
     *
     * @param id định danh chi nhánh
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_BRANCH_DELETE')")
    public ResponseEntity<BaseResponse<Void>> delete(@PathVariable String id) {
        log.info("Deleting branch: id={}", id);
        branchService.delete(id);
        return ResponseEntity.ok(BaseResponse.success(null, "Branch deleted successfully"));
    }

    /**
     * Lấy chi tiết chi nhánh theo định danh.
     *
     * @param id định danh chi nhánh
     * @return phản hồi HTTP chứa kết quả chi nhánh
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<BranchResponse>> getById(@PathVariable String id) {
        log.info("Getting branch: id={}", id);
        BranchResponse response = branchService.getById(id);
        return ResponseEntity.ok(BaseResponse.success(response, "Branch retrieved successfully"));
    }

    /**
     * Lấy một trang chi nhánh theo bộ lọc của yêu cầu.
     *
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu chi nhánh
     */
    @GetMapping
    public ResponseEntity<BaseResponse<PageResponse<BranchSummaryResponse>>> getAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting branches");
        PageResponse<BranchSummaryResponse> response = branchService.getSummaries(pageable);
        return ResponseEntity.ok(BaseResponse.success(response, "Branches retrieved successfully"));
    }

    /**
     * Liệt kê chi nhánh đang hoạt động.
     *
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu chi nhánh
     */
    @GetMapping("/active")
    public ResponseEntity<BaseResponse<PageResponse<BranchOptionResponse>>> getAllActive(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting active branches");
        PageResponse<BranchOptionResponse> response = branchService.getActiveOptions(pageable);
        return ResponseEntity.ok(BaseResponse.success(response, "Active branches retrieved successfully"));
    }
}
