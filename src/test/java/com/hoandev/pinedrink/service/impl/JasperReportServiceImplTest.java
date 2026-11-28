package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.dto.report.SalesDetailReportDto;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JasperReportServiceImplTest {

    private final JasperReportServiceImpl service = new JasperReportServiceImpl();

    @Test
    void generatesValidPdfAndXlsxFromTheSameTemplate() throws Exception {
        SalesDetailReportResult row = new SalesDetailReportResult(
                "ORD-001",
                LocalDateTime.of(2026, 11, 28, 10, 15),
                "CN01",
                "Pine Drink Demo",
                "SP01",
                "Bạc xỉu đá",
                "Size M",
                2,
                new BigDecimal("25000"),
                new BigDecimal("50000"),
                "PICKUP",
                "CASH",
                "Khách thử nghiệm",
                1L,
                new BigDecimal("50000"));
        SalesDetailReportDto data = SalesDetailReportDto.builder()
                .title("BẢNG KÊ CHI TIẾT BÁN HÀNG")
                .branchName("CN01 - Pine Drink Demo")
                .dateRange("01/11/2026 - 28/11/2026")
                .generatedAt("28/11/2026 10:30")
                .totalRows(1)
                .reportTotal(new BigDecimal("50000"))
                .items(List.of(row))
                .build();

        byte[] pdf = service.generateSalesDetail(data, ReportFileFormat.PDF);
        byte[] xlsx = service.generateSalesDetail(data, ReportFileFormat.XLSX);

        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.ISO_8859_1));
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals(1, workbook.getNumberOfSheets());
            assertTrue(workbook.getSheetAt(0).getPhysicalNumberOfRows() > 0);
        }
    }
}
