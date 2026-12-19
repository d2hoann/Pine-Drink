package com.hoandev.pinedrink.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.CashClosing;
import com.hoandev.pinedrink.entity.dto.request.Report.CashClosingExportRequest;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.repository.CashClosingRepository;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.SalesReconciliationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.hoandev.pinedrink.entity.enums.ReconciliationChannel.CASH;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CashClosingReportServiceImplTest {
    private static final LocalDate DATE = LocalDate.of(2020, 8, 10);
    private static final String BRANCH = "branch-1";
    private static final String ACTOR = "admin-1";
    private static final CashClosingExportRequest REQUEST = new CashClosingExportRequest(BRANCH, DATE, DATE, ReportFileFormat.PDF);

    @Mock private CashClosingRepository closings;
    @Mock private SalesReconciliationService reconciliation;
    @Mock private JasperReportService jasper;

    @Test
    void exportsImmediatelyBelowThreshold() {
        var service = new CashClosingReportServiceImpl(closings, reconciliation, jasper, new ObjectMapper().findAndRegisterModules(), 2);
        when(closings.countExportRows(eq(BRANCH), eq("APPROVED"), eq(DATE), eq(DATE), any())).thenReturn(1L);
        when(closings.findByBranchIdAndStatusAndBusinessDateBetweenAndApprovedAtLessThanEqualOrderByBusinessDateDesc(
                eq(BRANCH), eq("APPROVED"), eq(DATE), eq(DATE), any())).thenReturn(List.of(closing()));
        when(jasper.generateCashClosing(any(), eq(ReportFileFormat.PDF))).thenReturn(new byte[]{1, 2, 3});

        var result = service.planExport(ACTOR, REQUEST);
        assertArrayEquals(new byte[]{1, 2, 3}, result.file().content());
        assertNull(result.filters());
    }

    @Test
    void defersAtThresholdAndReusesCutoffWhenWorkerRenders() {
        var mapper = new ObjectMapper().findAndRegisterModules();
        var service = new CashClosingReportServiceImpl(closings, reconciliation, jasper, mapper, 2);
        when(closings.countExportRows(eq(BRANCH), eq("APPROVED"), eq(DATE), eq(DATE), any())).thenReturn(2L);

        var queued = service.planExport(ACTOR, REQUEST);
        assertNull(queued.file());
        verifyNoInteractions(jasper);
        var filters = assertDoesNotThrow(() -> mapper.readValue(queued.filters(), CashClosingExportRequest.Filters.class));
        when(closings.findByBranchIdAndStatusAndBusinessDateBetweenAndApprovedAtLessThanEqualOrderByBusinessDateDesc(
                BRANCH, "APPROVED", DATE, DATE, filters.asOf())).thenReturn(List.of(closing()));
        when(jasper.generateCashClosing(any(), eq(ReportFileFormat.PDF))).thenReturn(new byte[]{1});

        service.validateJobRequest(ACTOR, BRANCH, queued.filters(), ReportFileFormat.PDF);
        assertArrayEquals(new byte[]{1}, service.exportJob(BRANCH, queued.filters(), ReportFileFormat.PDF).content());
    }

    private CashClosing closing() {
        var branch = new Branch();
        branch.setCode("CN01");
        branch.setName("Chi nhánh kiểm thử");
        var closing = new CashClosing();
        closing.setBusinessDate(DATE);
        closing.setBranch(branch);
        closing.setOpeningCash(BigDecimal.ZERO);
        closing.setApprovedAt(LocalDateTime.of(2020, 8, 10, 23, 0));
        closing.setChannels(List.of(new CashClosing.Channel(CASH, 1, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO)));
        return closing;
    }
}
