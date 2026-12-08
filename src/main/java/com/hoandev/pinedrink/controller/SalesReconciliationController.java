package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Report.CashClosingExportRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.CreateReportJobRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.SubmitClosingRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Report.ReconciliationResponse;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.ReportType;
import com.hoandev.pinedrink.repository.result.ReconciliationPayment;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.CashClosingReportService;
import com.hoandev.pinedrink.service.ReportJobService;
import com.hoandev.pinedrink.service.SalesReconciliationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static com.hoandev.pinedrink.utils.Constants.*;

/** API đối soát nguồn tiền và duyệt chốt quỹ theo ngày. */
@RestController
@RequestMapping("/api/v1/sales-reconciliation")
@RequiredArgsConstructor
public class SalesReconciliationController {
    private static final String VIEW = "hasAuthority('PERM_" + RECONCILIATION_VIEW + "')";
    private static final String SUBMIT = "hasAuthority('PERM_" + RECONCILIATION_SUBMIT + "')";
    private static final String APPROVE = "hasAuthority('PERM_" + RECONCILIATION_APPROVE + "')";

    private final SalesReconciliationService service;
    private final CashClosingReportService reportService;
    private final ReportJobService reportJobService;

    @GetMapping("/branches")
    @PreAuthorize(VIEW)
    public BaseResponse<List<ReconciliationResponse.BranchOption>> branches(@AuthenticationPrincipal UserPrincipal user) {
        return BaseResponse.success(service.branches(user.getId()), "Đã tải chi nhánh");
    }

    @GetMapping("/{branchId}/{date}")
    @PreAuthorize(VIEW)
    public BaseResponse<ReconciliationResponse> overview(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String branchId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return BaseResponse.success(service.overview(user.getId(), branchId, date), "Đã tải số liệu đối soát");
    }

    @GetMapping("/{branchId}/{date}/payments")
    @PreAuthorize(VIEW)
    public BaseResponse<PageResponse<ReconciliationPayment>> payments(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String branchId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return BaseResponse.success(service.payments(user.getId(), branchId, date, page, size), "Đã tải giao dịch");
    }

    @PutMapping("/{branchId}/{date}/closing")
    @PreAuthorize(VIEW + " and " + SUBMIT)
    public BaseResponse<ReconciliationResponse.Closing> submit(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String branchId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody SubmitClosingRequest request) {
        return BaseResponse.success(service.submit(user.getId(), branchId, date, request), "Đã gửi duyệt phiếu");
    }

    @PostMapping("/{branchId}/{date}/approve")
    @PreAuthorize(VIEW + " and " + APPROVE)
    public BaseResponse<ReconciliationResponse.Closing> approve(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String branchId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @RequestParam long version) {
        return BaseResponse.success(service.approve(user.getId(), branchId, date, version), "Đã duyệt chốt quỹ");
    }

    @GetMapping("/{branchId}/history")
    @PreAuthorize(VIEW)
    public BaseResponse<PageResponse<ReconciliationResponse.Closing>> history(
            @AuthenticationPrincipal UserPrincipal user, @PathVariable String branchId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return BaseResponse.success(service.history(user.getId(), branchId, fromDate, toDate, page, size),
                "Đã tải lịch sử chốt quỹ");
    }

    @PostMapping("/export")
    @PreAuthorize(VIEW + " and hasAuthority('PERM_REPORT_CREATE') and hasAuthority('PERM_REPORT_VIEW')")
    public ResponseEntity<?> export(
            @AuthenticationPrincipal UserPrincipal user, @Valid @RequestBody CashClosingExportRequest request) {
        var plan = reportService.planExport(user.getId(), request);
        if (plan.file() != null) {
            var file = plan.file();
            MediaType type = file.format() == ReportFileFormat.PDF ? MediaType.APPLICATION_PDF
                    : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            return ResponseEntity.ok().contentType(type)
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.filename()).build().toString())
                    .body(file.content());
        }
        var job = new CreateReportJobRequest();
        job.setBranchId(request.branchId());
        job.setFilters(plan.filters());
        job.setReportType(ReportType.CASH_CLOSING);
        job.setFileFormat(request.fileFormat());
        return ResponseEntity.accepted().contentType(MediaType.APPLICATION_JSON)
                .body(BaseResponse.success(reportJobService.createJob(job, user.getId())));
    }
}
