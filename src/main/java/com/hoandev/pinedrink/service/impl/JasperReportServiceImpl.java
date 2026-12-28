package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportDto;
import com.hoandev.pinedrink.entity.dto.report.SalesDetailReportDto;
import com.hoandev.pinedrink.entity.dto.report.CashClosingReportDto;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.service.JasperReportService;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Render các mẫu Jasper thành PDF hoặc XLSX. */
@Slf4j
@Service
public class JasperReportServiceImpl implements JasperReportService {

    @Override
    public byte[] generateProductCatalogPdf(ProductCatalogReportDto data) {
        Map<String, Object> params = new HashMap<>();
        params.put("title", data.getTitle());
        params.put("generatedAt", data.getGeneratedAt());
        params.put("statusFilter", data.getStatusFilter());
        params.put("categoryFilter", data.getCategoryFilter());
        params.put("totalProducts", data.getTotalProducts());
        JasperPrint print = fill("reports/product-catalog.jrxml", params, data.getItems());
        try {
            return JasperExportManager.exportReportToPdf(print);
        } catch (Exception e) {
            throw reportError("Không thể tạo PDF danh mục sản phẩm", e);
        }
    }

    @Override
    public byte[] generateSalesDetail(SalesDetailReportDto data, ReportFileFormat format) {
        Map<String, Object> params = new HashMap<>();
        params.put("title", data.getTitle());
        params.put("branchName", data.getBranchName());
        params.put("dateRange", data.getDateRange());
        params.put("generatedAt", data.getGeneratedAt());
        params.put("totalRows", data.getTotalRows());
        params.put("reportTotal", data.getReportTotal());
        if (!data.getItems().isEmpty()) {
            SalesDetailReportResult totals = data.getItems().get(0);
            params.put("discountTotal", totals.getDiscountTotal());
            params.put("deliveryTotal", totals.getDeliveryTotal());
            params.put("netTotal", totals.getNetTotal());
        }
        return generateTable("reports/sales-detail.jrxml", params, data.getItems(), format);
    }

    @Override
    public byte[] generateCashClosing(CashClosingReportDto data, ReportFileFormat format) {
        Map<String, Object> params = new HashMap<>();
        params.put("branchName", data.branchName());
        params.put("dateRange", data.dateRange());
        return generateTable("reports/cash-closing.jrxml", params, data.rows(), format);
    }

    /** {@inheritDoc} */
    @Override
    public byte[] generateTable(String template, Map<String, Object> params, Collection<?> rows, ReportFileFormat format) {
        params.put(JRParameter.IS_IGNORE_PAGINATION, format == ReportFileFormat.XLSX);
        JasperPrint print = fill(template, params, rows);
        return switch (format) {
            case PDF -> exportPdf(print);
            case XLSX -> exportXlsx(print);
            default -> throw new BaseException(ErrorCode.REPORT_001);
        };
    }

    private JasperPrint fill(String templatePath, Map<String, Object> params, Collection<?> rows) {
        try (InputStream template = new ClassPathResource(templatePath).getInputStream()) {
            JasperReport report = JasperCompileManager.compileReport(template);
            return JasperFillManager.fillReport(report, params, new JRBeanCollectionDataSource(rows));
        } catch (Exception e) {
            throw reportError("Không thể dựng báo cáo Jasper", e);
        }
    }

    private byte[] exportPdf(JasperPrint print) {
        try {
            return JasperExportManager.exportReportToPdf(print);
        } catch (Exception e) {
            throw reportError("Không thể tạo tệp PDF", e);
        }
    }

    private byte[] exportXlsx(JasperPrint print) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(print));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));

            SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
            configuration.setDetectCellType(true);
            configuration.setRemoveEmptySpaceBetweenRows(true);
            configuration.setWhitePageBackground(false);
            configuration.setOnePagePerSheet(false);
            exporter.setConfiguration(configuration);
            exporter.exportReport();
            return output.toByteArray();
        } catch (Exception e) {
            throw reportError("Không thể tạo tệp Excel", e);
        }
    }

    private BaseException reportError(String message, Exception cause) {
        log.error(message, cause);
        return new BaseException(ErrorCode.COM_002, message);
    }
}
