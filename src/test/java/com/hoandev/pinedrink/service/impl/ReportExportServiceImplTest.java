package com.hoandev.pinedrink.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.mapper.ProductCatalogReportMapper;
import com.hoandev.pinedrink.repository.ExportRequestRepository;
import com.hoandev.pinedrink.repository.ProductRepository;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.ReportStorageService;
import com.hoandev.pinedrink.service.SalesDetailReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportExportServiceImplTest {
    @Mock private ExportRequestRepository exportRequestRepository;
    @Mock private JasperReportService jasperReportService;
    @Mock private ReportStorageService reportStorageService;
    @Mock private ObjectMapper objectMapper;
    @Mock private ProductRepository productRepository;
    @Mock private ProductCatalogReportMapper productCatalogReportMapper;
    @Mock private SalesDetailReportService salesDetailReportService;
    @InjectMocks private ReportExportServiceImpl service;

    @Test
    void duplicateQueueMessageDoesNotGenerateAnotherFile() {
        when(exportRequestRepository.claimPending(eq("job-1"), eq("PENDING"), eq("RUNNING"), any()))
                .thenReturn(0);

        service.export("job-1");

        verify(exportRequestRepository, never()).findByIdWithRequestedBy("job-1");
        verify(reportStorageService, never()).save(any(), any(), any());
    }
}
