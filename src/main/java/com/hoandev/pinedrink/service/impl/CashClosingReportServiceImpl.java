package com.hoandev.pinedrink.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.dto.report.CashClosingReportDto;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.request.Report.CashClosingExportRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.CashClosingExportRequest.Filters;
import com.hoandev.pinedrink.entity.enums.ReconciliationChannel;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.CashClosingRepository;
import com.hoandev.pinedrink.service.CashClosingReportService;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.SalesReconciliationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.hoandev.pinedrink.service.impl.SalesReconciliationServiceImpl.APPROVED;
import static com.hoandev.pinedrink.utils.Constants.RECONCILIATION_VIEW;

/** Chọn luồng xuất dựa trên số dòng thực tế của các phiếu đã duyệt. */
@Service
@Transactional(readOnly = true)
public class CashClosingReportServiceImpl implements CashClosingReportService {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CashClosingRepository closingRepository;
    private final SalesReconciliationService reconciliationService;
    private final JasperReportService jasperReportService;
    private final ObjectMapper objectMapper;
    private final int asyncThresholdRows;

    public CashClosingReportServiceImpl(CashClosingRepository closingRepository, SalesReconciliationService reconciliationService,
                                        JasperReportService jasperReportService, ObjectMapper objectMapper,
                                        @Value("${app.report.export.async-threshold-rows}") int asyncThresholdRows) {
        this.closingRepository = closingRepository;
        this.reconciliationService = reconciliationService;
        this.jasperReportService = jasperReportService;
        this.objectMapper = objectMapper;
        this.asyncThresholdRows = asyncThresholdRows;
    }

    @Override
    public ExportPlan planExport(String actor, CashClosingExportRequest request) {
        reconciliationService.requirePermission(actor, request.branchId(), RECONCILIATION_VIEW);
        var filters = new Filters(request.fromDate(), request.toDate(), LocalDateTime.now());
        validate(filters, request.fileFormat());
        long rows = closingRepository.countExportRows(request.branchId(), APPROVED, filters.fromDate(), filters.toDate(), filters.asOf());
        if (rows == 0) {
            throw noApprovedClosing();
        }
        if (rows >= asyncThresholdRows) {
            return new ExportPlan(null, objectMapper.valueToTree(filters).toString());
        }
        return new ExportPlan(render(request.branchId(), filters, request.fileFormat()), null);
    }

    @Override
    public void validateJobRequest(String actor, String branchId, String filters, ReportFileFormat format) {
        reconciliationService.requirePermission(actor, branchId, RECONCILIATION_VIEW);
        validate(readFilters(filters), format);
    }

    @Override
    public GeneratedReportFile exportJob(String branchId, String filters, ReportFileFormat format) {
        var criteria = readFilters(filters);
        validate(criteria, format);
        return render(branchId, criteria, format);
    }

    private GeneratedReportFile render(String branchId, Filters filters, ReportFileFormat format) {
        var closings = closingRepository
                .findByBranchIdAndStatusAndBusinessDateBetweenAndApprovedAtLessThanEqualOrderByBusinessDateDesc(
                        branchId, APPROVED, filters.fromDate(), filters.toDate(), filters.asOf());
        if (closings.isEmpty()) {
            throw noApprovedClosing();
        }
        var branch = closings.get(0).getBranch();
        var rows = closings.stream().flatMap(closing -> closing.getChannels().stream()
                .map(channel -> new CashClosingReportDto.Row(
                        closing.getBusinessDate().format(DATE), channel.channel().getLabel(),
                        channel.channel() == ReconciliationChannel.CASH ? closing.getOpeningCash() : BigDecimal.ZERO,
                        channel.paidAmount(), channel.expectedAmount(), channel.actualAmount(), channel.difference(),
                        closing.getSubmittedByName(), closing.getApprovedByName(),
                        closing.getApprovedAt().format(DATE_TIME), closing.getNote())))
                .toList();
        String range = filters.fromDate().format(DATE);
        if (!filters.fromDate().equals(filters.toDate())) {
            range += " – " + filters.toDate().format(DATE);
        }
        var data = new CashClosingReportDto(branch.getCode() + " - " + branch.getName(), range, rows);
        return new GeneratedReportFile(jasperReportService.generateCashClosing(data, format),
                "chot-quy-" + filters.fromDate() + "." + format.name().toLowerCase(Locale.ROOT), format);
    }

    private Filters readFilters(String filters) {
        try {
            return objectMapper.readValue(filters, Filters.class);
        } catch (JsonProcessingException | IllegalArgumentException e) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
    }

    private void validate(Filters filters, ReportFileFormat format) {
        if (format != ReportFileFormat.PDF && format != ReportFileFormat.XLSX) {
            throw new BaseException(ErrorCode.REPORT_001);
        }
        if (filters == null || filters.asOf() == null || filters.asOf().isAfter(LocalDateTime.now())) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
        SalesReconciliationServiceImpl.validateRange(filters.fromDate(), filters.toDate());
    }

    private BaseException noApprovedClosing() {
        return new BaseException(ErrorCode.COM_005, "Khoảng ngày đã chọn chưa có phiếu được duyệt.");
    }
}
