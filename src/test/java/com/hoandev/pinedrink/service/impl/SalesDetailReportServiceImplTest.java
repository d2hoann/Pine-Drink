package com.hoandev.pinedrink.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.Branch;
import com.hoandev.pinedrink.entity.dto.request.Report.SalesDetailReportRequest;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.repository.BranchRepository;
import com.hoandev.pinedrink.repository.OrderRepository;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.hoandev.pinedrink.service.AccessScopeService;
import com.hoandev.pinedrink.service.JasperReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalesDetailReportServiceImplTest {
    @Mock private OrderRepository orderRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private AccessScopeService accessScopeService;
    @Mock private JasperReportService jasperReportService;

    private SalesDetailReportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SalesDetailReportServiceImpl(
                orderRepository,
                branchRepository,
                accessScopeService,
                jasperReportService,
                new ObjectMapper().findAndRegisterModules(),
                2_000);
    }

    @ParameterizedTest
    @CsvSource({
            "PDF, 1999, true", "PDF, 2000, false", "PDF, 2001, false",
            "XLSX, 1999, true", "XLSX, 2000, false", "XLSX, 2001, false"
    })
    void exportsInlineOnlyBelowTheThreshold(ReportFileFormat format, long totalRows, boolean inline) {
        Branch branch = new Branch();
        branch.setCode("CN01");
        branch.setName("Pine Drink Demo");
        when(branchRepository.findById("branch-1")).thenReturn(Optional.of(branch));

        SalesDetailReportRequest request = new SalesDetailReportRequest();
        request.setBranchId("branch-1");
        request.setFromDate(LocalDate.now().minusDays(1));
        request.setToDate(LocalDate.now());
        request.setProductId("product-1");
        request.setFileFormat(format);

        SalesDetailReportResult firstRow = mock(SalesDetailReportResult.class);
        when(firstRow.getTotalRows()).thenReturn(totalRows);
        when(orderRepository.findSalesDetailReport(
                "branch-1", request.getFromDate(), request.getToDate(), "product-1", 0, 2_000))
                .thenReturn(List.of(firstRow));
        if (inline) {
            when(firstRow.getReportTotal()).thenReturn(BigDecimal.TEN);
            when(jasperReportService.generateSalesDetail(any(), eq(format))).thenReturn(new byte[]{1});
        }

        var result = service.exportIfSmall(request);
        assertEquals(inline, result.isPresent());
        if (inline) {
            assertEquals(format, result.orElseThrow().format());
        } else {
            verify(jasperReportService, never()).generateSalesDetail(any(), any());
        }
    }
}
