package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.dto.response.Branch.BranchResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.DashboardDataResponse;
import com.hoandev.pinedrink.entity.enums.BranchStatus;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.BranchMapper;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.DashboardRepository;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Triển khai nghiệp vụ bảng điều khiển kinh doanh theo hợp đồng của dịch vụ. */
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final int DEFAULT_TOP_PRODUCT_LIMIT = 10;
    private static final int MAX_TOP_PRODUCT_LIMIT = 50;
    private static final long MAX_RANGE_DAYS = 366;

    private final DashboardRepository dashboardRepository;
    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;
    private final AccessScopeService accessScopeService;

    /**
     * Khởi tạo thành phần xử lý bảng điều khiển kinh doanh với các phụ thuộc cần dùng.
     *
     * @param dashboardRepository repository truy cập bảng điều khiển kinh doanh
     * @param branchRepository repository truy cập chi nhánh
     * @param branchMapper bộ ánh xạ dữ liệu chi nhánh
     * @param accessScopeService dịch vụ phạm vi truy cập được sử dụng
     */
    public DashboardServiceImpl(DashboardRepository dashboardRepository, BranchRepository branchRepository, BranchMapper branchMapper, AccessScopeService accessScopeService) {
        this.dashboardRepository = dashboardRepository;
        this.branchRepository = branchRepository;
        this.branchMapper = branchMapper;
        this.accessScopeService = accessScopeService;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public DashboardDataResponse getAllData(LocalDate fromDate, LocalDate toDate, String branchId, Integer limit) {
        validateDateRange(fromDate, toDate);
        AccessScopeContext scope = accessScopeService.resolveCurrentScope();
        String allowedBranchId = resolveBranchFilter(branchId, scope);
        int normalizedLimit = normalizeLimit(limit);

        DashboardDataResponse.DashboardDataResponseBuilder builder = DashboardDataResponse.builder()
                .overview(dashboardRepository.getOverview(fromDate, toDate, allowedBranchId))
                .revenueTrend(dashboardRepository.getRevenueTrend(fromDate, toDate, allowedBranchId))
                .orderStatus(dashboardRepository.getOrderStatus(fromDate, toDate, allowedBranchId))
                .topProducts(dashboardRepository.getTopProducts(fromDate, toDate, allowedBranchId, normalizedLimit))
                .availableBranches(resolveAvailableBranches(scope));

        if (allowedBranchId == null) {
            builder.branchPerformance(dashboardRepository.getBranchPerformance(fromDate, toDate));
        }

        return builder.build();
    }

    /**
     * Kiểm tra tính hợp lệ của ngày Range.
     *
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     */
    private void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null) {
            throw new BaseException(ErrorCode.COM_004, "fromDate và toDate là bắt buộc");
        }
        if (fromDate.isAfter(toDate)) {
            throw new BaseException(ErrorCode.COM_004, "fromDate phải nhỏ hơn hoặc bằng toDate");
        }
        if (ChronoUnit.DAYS.between(fromDate, toDate) > MAX_RANGE_DAYS) {
            throw new BaseException(ErrorCode.COM_004, "Khoảng ngày không được vượt quá 366 ngày");
        }
    }

    /**
     * Xác định chi nhánh Filter từ dữ liệu hiện có.
     *
     * @param branchId định danh chi nhánh
     * @param scope phạm vi phân quyền
     * @return giá trị kiểu {@code String} dùng cho bước xử lý tiếp theo
     */
    private String resolveBranchFilter(String branchId, AccessScopeContext scope) {
        String normalizedBranchId = normalizeNullable(branchId);
        if (scope.fullAccess()) {
            return normalizedBranchId;
        }
        if (normalizedBranchId == null) {
            throw new BaseException(ErrorCode.AUTH_007, "branchId là bắt buộc với người dùng thuộc phạm vi chi nhánh");
        }
        if (!scope.branchIds().contains(normalizedBranchId)) {
            throw new BaseException(ErrorCode.AUTH_007);
        }
        return normalizedBranchId;
    }

    /**
     * Xác định số lượng còn khả dụng Branches từ dữ liệu hiện có.
     *
     * @param scope phạm vi phân quyền
     * @return danh sách chi nhánh thỏa các điều kiện yêu cầu
     */
    private List<BranchResponse> resolveAvailableBranches(AccessScopeContext scope) {
        if (!scope.fullAccess() && scope.branchIds().isEmpty()) {
            return List.of();
        }
        List<Branch> branches = scope.fullAccess()
                ? branchRepository.findByStatusOrderByCreatedAtDesc(BranchStatus.ACTIVE.getValue())
                : branchRepository.findActiveBranchesByIds(
                scope.branchIds(), BranchStatus.ACTIVE.getValue());
        return branches.stream().map(branchMapper::toResponse).toList();
    }

    /**
     * Chuẩn hóa giới hạn trước khi sử dụng.
     *
     * @param limit số kết quả tối đa
     * @return giới hạn trước khi sử dụng
     */
    private int normalizeLimit(Integer limit) {
        if (limit == null) {
            return DEFAULT_TOP_PRODUCT_LIMIT;
        }
        if (limit < 1 || limit > MAX_TOP_PRODUCT_LIMIT) {
            throw new BaseException(ErrorCode.COM_004, "limit phải nằm trong khoảng 1 đến 50");
        }
        return limit;
    }

    /**
     * Chuẩn hóa giá trị có thể để trống trước khi sử dụng.
     *
     * @param value giá trị
     * @return giá trị có thể để trống trước khi sử dụng
     */
    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
