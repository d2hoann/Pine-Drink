package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.dto.report.SalesDetailReportDto;
import com.hoandev.pinedrink.entity.dto.report.CashClosingReportDto;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportDto;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportItemDto;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.lowagie.text.pdf.PdfDictionary;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JasperReportServiceImplTest {

    private final JasperReportServiceImpl service = new JasperReportServiceImpl();

    @Test
    void cashClosingPrintsVietnameseAndExportsNumericVariance() throws Exception {
        var row = new CashClosingReportDto.Row("01/12/2026", "Tiền mặt tại quầy",
                new BigDecimal("500000"), new BigDecimal("1850000"), new BigDecimal("2350000"),
                new BigDecimal("2330000"), new BigDecimal("-20000.25"), "Nguyễn An",
                "Trần Bình", "02/12/2026 08:00", "Thiếu tiền khi kiểm đếm");
        var data = new CashClosingReportDto("DEMO-QUY - Pine Drink", "01/12/2026", List.of(row));
        assertEmbeddedAccountingFonts(service.generateCashClosing(data, ReportFileFormat.PDF),
                "BIÊN BẢN ĐỐI SOÁT VÀ CHỐT QUỸ", "Tiền mặt tại quầy", "Thiếu tiền khi kiểm đếm");

        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(service.generateCashClosing(data, ReportFileFormat.XLSX)))) {
            boolean hasVariance = false;
            for (var sheetRow : workbook.getSheetAt(0)) {
                for (var cell : sheetRow) {
                    if (cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC
                            && cell.getNumericCellValue() == -20000.25) {
                        hasVariance = true;
                    }
                }
            }
            assertTrue(hasVariance);
        }
    }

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
        assertEmbeddedAccountingFonts(pdf, "BẢNG KÊ CHI TIẾT BÁN HÀNG", "Bạc xỉu đá", "Khách thử nghiệm");
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals(1, workbook.getNumberOfSheets());
            assertTrue(workbook.getSheetAt(0).getPhysicalNumberOfRows() > 0);
            for (var sheetRow : workbook.getSheetAt(0)) {
                for (var cell : sheetRow) {
                    if (!cell.toString().isBlank()) {
                        assertEquals("Times New Roman", workbook.getFontAt(cell.getCellStyle().getFontIndex()).getFontName());
                    }
                }
            }
        }
    }

    @Test
    void productCatalogEmbedsAllFontStylesAndKeepsVietnameseAcrossPages() throws Exception {
        byte[] pdf = service.generateProductCatalogPdf(productCatalogSample());
        assertEmbeddedAccountingFonts(pdf, "DANH SÁCH SẢN PHẨM", "Ngừng bán", "SP-028", "Ô long nướng", "Có", "Không");
        try (PdfReader reader = new PdfReader(pdf)) {
            assertTrue(reader.getNumberOfPages() > 1);
            var extractor = new PdfTextExtractor(reader);
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                assertTrue(extractor.getTextFromPage(page).contains("Trang " + page + " / " + reader.getNumberOfPages()));
            }
        }
    }

    static ProductCatalogReportDto productCatalogSample() {
        return ProductCatalogReportDto.builder()
                .title("DANH SÁCH SẢN PHẨM")
                .generatedAt("01/12/2026 15:30")
                .statusFilter("Tất cả")
                .categoryFilter("Tất cả")
                .totalProducts("28")
                .items(IntStream.rangeClosed(1, 28).mapToObj(i -> ProductCatalogReportItemDto.builder()
                        .productCode("SP-%03d".formatted(i))
                        .productName(i % 2 == 0 ? "Ô long nướng - Trân châu đường đen" : "Bạc xỉu đá")
                        .categoryName(i % 2 == 0 ? "Trà sữa" : "Cà phê")
                        .basePrice("35.000")
                        .status(i % 3 == 0 ? "INACTIVE" : "ACTIVE")
                        .preparationMinutes("10")
                        .featured(i % 2 == 0 ? "YES" : "NO")
                        .bestSeller("YES")
                        .variants("Cỡ M: 35.000 đ; Cỡ L: 42.000 đ")
                        .createdAt("01/12/2026")
                        .build()).toList())
                .build();
    }

    private void assertEmbeddedAccountingFonts(byte[] pdf, String... expectedText) throws Exception {
        try (PdfReader reader = new PdfReader(pdf)) {
            StringBuilder text = new StringBuilder();
            var extractor = new PdfTextExtractor(reader);
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                text.append(extractor.getTextFromPage(page));
                PdfDictionary fonts = reader.getPageN(page).getAsDict(PdfName.RESOURCES).getAsDict(PdfName.FONT);
                for (PdfName key : fonts.getKeys()) {
                    PdfDictionary font = fonts.getAsDict(key);
                    assertTrue(font.getAsName(PdfName.BASEFONT).toString().contains("LiberationSerif"));
                    PdfDictionary descendant = font.getAsArray(PdfName.DESCENDANTFONTS).getAsDict(0);
                    assertTrue(descendant.getAsDict(PdfName.FONTDESCRIPTOR).contains(PdfName.FONTFILE2));
                }
            }
            String normalized = text.toString().replaceAll("\\s+", "");
            for (String expected : expectedText) assertTrue(normalized.contains(expected.replaceAll("\\s+", "")), expected);
        }
    }
}
