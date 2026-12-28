package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.dto.report.BestSellerReportDto;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.report.RevenueReportDto;
import com.hoandev.pinedrink.entity.dto.request.Report.BestSellerReportRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.RevenueReportRequest;
import com.hoandev.pinedrink.entity.enums.BestSellerSort;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.RevenueGrouping;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.custom.Impl.SalesStatisticsRepository;
import com.hoandev.pinedrink.security.scope.AccessScopeContext;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.SalesStatisticsReportService;
import com.hoandev.pinedrink.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** Tổng hợp doanh thu và sản phẩm bán chạy từ các đơn đã hoàn tất. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesStatisticsReportServiceImpl implements SalesStatisticsReportService {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    private final SalesStatisticsRepository statisticsRepository;
    private final BranchRepository branchRepository;
    private final AccessScopeService accessScopeService;
    private final JasperReportService jasperReportService;

    /** {@inheritDoc} */
    @Override
    public RevenueReportDto revenue(RevenueReportRequest request) {
        ReportDateRange.validate(request.fromDate(), request.toDate());
        Set<String> branchIds = resolveBranches(request.branchId());
        if (branchIds != null && branchIds.isEmpty()) {
            return new RevenueReportDto(List.of(), totalOf(List.of()));
        }
        DateTimeFormatter periodFormat = request.groupBy() == RevenueGrouping.MONTH ? MONTH : Constants.DATE_FORMAT;
        List<RevenueReportDto.Row> rows = statisticsRepository
                .findRevenue(branchIds, request.fromDate(), request.toDate(), request.groupBy()).stream()
                .map(row -> revenueRow(LocalDate.parse(row[0].toString()).format(periodFormat), (String) row[1], (String) row[2],
                        ((Number) row[3]).longValue(), (BigDecimal) row[4], (BigDecimal) row[5], (BigDecimal) row[6], (BigDecimal) row[7]))
                .toList();
        return new RevenueReportDto(rows, totalOf(rows));
    }

    /** {@inheritDoc} */
    @Override
    public GeneratedReportFile exportRevenue(RevenueReportRequest request) {
        requireTableFormat(request.fileFormat());
        RevenueReportDto data = revenue(request);
        Map<String, Object> params = commonParams(request.branchId(), request.fromDate(), request.toDate());
        RevenueReportDto.Row total = data.total();
        params.put("totalOrders", total.getOrders());
        params.put("totalGoods", total.getGoodsAmount());
        params.put("totalDiscount", total.getDiscountAmount());
        params.put("totalDelivery", total.getDeliveryFee());
        params.put("totalRevenue", total.getRevenue());
        params.put("totalAverage", total.getAverageOrderValue());
        params.put("periodTitle", request.groupBy() == RevenueGrouping.MONTH ? "Tháng" : "Ngày");
        return export("reports/revenue.jrxml", params, data.rows(), "doanh-thu-chi-nhanh",
                request.fromDate(), request.toDate(), request.fileFormat());
    }

    /** {@inheritDoc} */
    @Override
    public BestSellerReportDto bestSellers(BestSellerReportRequest request) {
        ReportDateRange.validate(request.fromDate(), request.toDate());
        Set<String> branchIds = resolveBranches(request.branchId());
        List<Object[]> found = branchIds != null && branchIds.isEmpty() ? List.of() : statisticsRepository
                .findBestSellers(branchIds, request.fromDate(), request.toDate(), request.sortBy(), request.limit());
        if (found.isEmpty()) {
            return new BestSellerReportDto(List.of(), 0, BigDecimal.ZERO);
        }
        BigDecimal totalRevenue = (BigDecimal) found.get(0)[7];
        List<BestSellerReportDto.Row> rows = new ArrayList<>();
        for (Object[] row : found) {
            BigDecimal revenue = (BigDecimal) row[5];
            BigDecimal share = totalRevenue.signum() == 0 ? BigDecimal.ZERO
                    : revenue.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 1, RoundingMode.HALF_UP);
            rows.add(new BestSellerReportDto.Row(rows.size() + 1, (String) row[0], (String) row[1], (String) row[2],
                    ((Number) row[3]).longValue(), ((Number) row[4]).longValue(), revenue, share));
        }
        return new BestSellerReportDto(rows, ((Number) found.get(0)[6]).longValue(), totalRevenue);
    }

    /** {@inheritDoc} */
    @Override
    public GeneratedReportFile exportBestSellers(BestSellerReportRequest request) {
        requireTableFormat(request.fileFormat());
        BestSellerReportDto data = bestSellers(request);
        Map<String, Object> params = commonParams(request.branchId(), request.fromDate(), request.toDate());
        params.put("sortLabel", request.sortBy() == BestSellerSort.REVENUE ? "tiền hàng" : "số lượng bán");
        params.put("totalQuantity", data.totalQuantity());
        params.put("totalRevenue", data.totalRevenue());
        return export("reports/best-sellers.jrxml", params, data.rows(), "san-pham-ban-chay",
                request.fromDate(), request.toDate(), request.fileFormat());
    }

    /** Các chi nhánh cần tổng hợp, null nghĩa là tất cả. */
    private Set<String> resolveBranches(String branchId) {
        if (hasBranch(branchId)) {
            accessScopeService.assertCanAccessBranch(branchId);
            return Set.of(branchId);
        }
        AccessScopeContext scope = accessScopeService.resolveCurrentScope();
        return scope.fullAccess() ? null : scope.branchIds();
    }

    private Map<String, Object> commonParams(String branchId, LocalDate fromDate, LocalDate toDate) {
        String branchName = "Tất cả chi nhánh được cấp";
        if (hasBranch(branchId)) {
            Branch branch = branchRepository.findById(branchId).orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001));
            branchName = branch.getCode() + " - " + branch.getName();
        }
        Map<String, Object> params = new HashMap<>();
        params.put("branchName", branchName);
        params.put("dateRange", ReportDateRange.format(fromDate, toDate));
        return params;
    }

    private GeneratedReportFile export(String template, Map<String, Object> params, List<?> rows, String name,
                                       LocalDate fromDate, LocalDate toDate, ReportFileFormat format) {
        String filename = name + "-" + fromDate + "-" + toDate + "." + format.name().toLowerCase(Locale.ROOT);
        return new GeneratedReportFile(jasperReportService.generateTable(template, params, rows, format), filename, format);
    }

    private static RevenueReportDto.Row totalOf(List<RevenueReportDto.Row> rows) {
        return revenueRow("Tổng cộng", null, null, rows.stream().mapToLong(RevenueReportDto.Row::getOrders).sum(),
                sum(rows, RevenueReportDto.Row::getGoodsAmount), sum(rows, RevenueReportDto.Row::getDiscountAmount),
                sum(rows, RevenueReportDto.Row::getDeliveryFee), sum(rows, RevenueReportDto.Row::getRevenue));
    }

    private static RevenueReportDto.Row revenueRow(String period, String branchCode, String branchName, long orders,
                                                   BigDecimal goods, BigDecimal discount, BigDecimal delivery, BigDecimal revenue) {
        BigDecimal average = orders == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orders), 0, RoundingMode.HALF_UP);
        return new RevenueReportDto.Row(period, branchCode, branchName, orders, goods, discount, delivery, revenue, average);
    }

    private static BigDecimal sum(List<RevenueReportDto.Row> rows, Function<RevenueReportDto.Row, BigDecimal> amount) {
        return rows.stream().map(amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void requireTableFormat(ReportFileFormat format) {
        if (format != ReportFileFormat.PDF && format != ReportFileFormat.XLSX) {
            throw new BaseException(ErrorCode.REPORT_001);
        }
    }

    private static boolean hasBranch(String branchId) {
        return branchId != null && !branchId.isBlank();
    }
}
