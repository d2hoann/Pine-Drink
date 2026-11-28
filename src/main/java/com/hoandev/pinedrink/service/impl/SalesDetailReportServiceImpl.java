package com.hoandev.pinedrink.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.report.SalesDetailReportDto;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportFilters;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.SalesDetailReportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/** Triển khai báo cáo bán hàng trên một nguồn dữ liệu stored procedure. */
@Service
public class SalesDetailReportServiceImpl implements SalesDetailReportService {
    private static final int MAX_PREVIEW_SIZE = 100;
    private static final int MAX_ASYNC_ROWS = Integer.MAX_VALUE;
    private static final long MAX_REPORT_RANGE_DAYS = 366;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final OrderRepository orderRepository;
    private final BranchRepository branchRepository;
    private final AccessScopeService accessScopeService;
    private final JasperReportService jasperReportService;
    private final ObjectMapper objectMapper;
    private final int asyncThresholdRows;

    /** Khởi tạo dịch vụ với các thành phần truy vấn, phân quyền và kết xuất. */
    public SalesDetailReportServiceImpl(
            OrderRepository orderRepository,
            BranchRepository branchRepository,
            AccessScopeService accessScopeService,
            JasperReportService jasperReportService,
            ObjectMapper objectMapper,
            @Value("${app.report.export.async-threshold-rows}") int asyncThresholdRows) {
        Assert.isTrue(asyncThresholdRows > 0, "Ngưỡng xử lý nền phải lớn hơn 0");
        this.orderRepository = orderRepository;
        this.branchRepository = branchRepository;
        this.accessScopeService = accessScopeService;
        this.jasperReportService = jasperReportService;
        this.objectMapper = objectMapper;
        this.asyncThresholdRows = asyncThresholdRows;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SalesDetailReportResult> preview(SalesDetailReportRequest request, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PREVIEW_SIZE) {
            throw new BaseException(ErrorCode.COM_004);
        }
        validateRequest(request, true);
        List<SalesDetailReportResult> rows = query(request, page * size, size);
        long totalRows = rows.isEmpty() ? 0 : rows.get(0).getTotalRows();
        return PageResponse.from(new PageImpl<>(rows, PageRequest.of(page, size), totalRows));
    }

    @Override
    public Optional<GeneratedReportFile> exportIfSmall(SalesDetailReportRequest request) {
        Branch branch = validateRequest(request, true);
        List<SalesDetailReportResult> rows = query(request, 0, asyncThresholdRows);
        if (!rows.isEmpty() && rows.get(0).getTotalRows() >= asyncThresholdRows) {
            return Optional.empty();
        }
        return Optional.of(render(request, branch, rows));
    }

    @Override
    @Transactional(readOnly = true)
    public void validateJobRequest(String branchId, String filters, ReportFileFormat format) {
        validateRequest(toRequest(branchId, filters, format), true);
    }

    @Override
    public GeneratedReportFile exportJob(String branchId, String filters, ReportFileFormat format) {
        SalesDetailReportRequest request = toRequest(branchId, filters, format);
        Branch branch = validateRequest(request, false);
        return render(request, branch, query(request, 0, MAX_ASYNC_ROWS));
    }

    private List<SalesDetailReportResult> query(SalesDetailReportRequest request, int offset, int limit) {
        return orderRepository.findSalesDetailReport(
                request.getBranchId(),
                request.getFromDate(),
                request.getToDate(),
                normalize(request.getProductId()),
                offset,
                limit);
    }

    private GeneratedReportFile render(
            SalesDetailReportRequest request,
            Branch branch,
            List<SalesDetailReportResult> rows) {
        long totalRows = rows.isEmpty() ? 0 : rows.get(0).getTotalRows();
        BigDecimal reportTotal = rows.isEmpty() ? BigDecimal.ZERO : rows.get(0).getReportTotal();
        SalesDetailReportDto data = SalesDetailReportDto.builder()
                .title("BẢNG KÊ CHI TIẾT BÁN HÀNG")
                .branchName(branch.getCode() + " - " + branch.getName())
                .dateRange(request.getFromDate().format(DATE_FORMAT) + " - " + request.getToDate().format(DATE_FORMAT))
                .generatedAt(LocalDateTime.now().format(DATE_TIME_FORMAT))
                .totalRows(totalRows)
                .reportTotal(reportTotal)
                .items(rows)
                .build();

        String extension = request.getFileFormat().name().toLowerCase();
        String filename = "bang-ke-chi-tiet-ban-hang-"
                + request.getFromDate() + "-" + request.getToDate() + "." + extension;
        return new GeneratedReportFile(
                jasperReportService.generateSalesDetail(data, request.getFileFormat()),
                filename,
                request.getFileFormat());
    }

    private Branch validateRequest(SalesDetailReportRequest request, boolean checkAccess) {
        if (request == null || request.getBranchId() == null || request.getBranchId().isBlank()
                || request.getFromDate() == null || request.getToDate() == null) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
        if (request.getFileFormat() != ReportFileFormat.PDF
                && request.getFileFormat() != ReportFileFormat.XLSX) {
            throw new BaseException(ErrorCode.REPORT_001);
        }
        if (request.getFromDate().isAfter(request.getToDate())) {
            throw new BaseException(ErrorCode.REPORT_004);
        }
        if (request.getFromDate().isAfter(LocalDate.now())) {
            throw new BaseException(ErrorCode.REPORT_005);
        }
        if (request.getToDate().isAfter(LocalDate.now())) {
            throw new BaseException(ErrorCode.REPORT_006);
        }
        if (ChronoUnit.DAYS.between(request.getFromDate(), request.getToDate()) > MAX_REPORT_RANGE_DAYS) {
            throw new BaseException(ErrorCode.REPORT_007);
        }
        if (checkAccess) {
            accessScopeService.assertCanAccessBranch(request.getBranchId());
        }
        return branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new BaseException(ErrorCode.BRANCH_001));
    }

    private SalesDetailReportRequest toRequest(String branchId, String filters, ReportFileFormat format) {
        try {
            SalesDetailReportFilters stored = objectMapper.readValue(filters, SalesDetailReportFilters.class);
            SalesDetailReportRequest request = new SalesDetailReportRequest();
            request.setBranchId(branchId);
            request.setFromDate(stored.getFromDate());
            request.setToDate(stored.getToDate());
            request.setProductId(stored.getProductId());
            request.setFileFormat(format);
            return request;
        } catch (Exception e) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
