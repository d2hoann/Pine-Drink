package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.dto.request.Report.ProductReportRequest;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.ExportRequest;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportDto;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.enums.ExportRequestStatus;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.entity.enums.ReportType;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.mapper.ProductCatalogReportMapper;
import com.hoandev.pinedrink.repository.ExportRequestRepository;
import com.hoandev.pinedrink.repository.ProductRepository;
import com.hoandev.pinedrink.repository.result.ProductCatalogResult;
import com.hoandev.pinedrink.service.JasperReportService;
import com.hoandev.pinedrink.service.CashClosingReportService;
import com.hoandev.pinedrink.service.ReportExportService;
import com.hoandev.pinedrink.service.ReportStorageService;
import com.hoandev.pinedrink.service.SalesDetailReportService;
import com.hoandev.pinedrink.utils.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation mặc định của {@link ReportExportService}.
 * <p>
 * Service này thực hiện luồng xuất báo cáo thực tế sau khi bộ lắng nghe
 * RabbitMQ
 * nhận được thông điệp job. Việc giữ logic này ở tầng service giúp luồng xử lý
 * có thể
 * tái sử dụng và giữ package queue chỉ tập trung vào trách nhiệm vận chuyển
 * thông điệp.
 */
@Slf4j
@Service
public class ReportExportServiceImpl implements ReportExportService {

    private final ExportRequestRepository exportRequestRepository;
    private final JasperReportService jasperReportService;
    private final ReportStorageService reportStorageService;
    private final ObjectMapper objectMapper;
    private final ProductRepository productRepository;
    private final ProductCatalogReportMapper productCatalogReportMapper;
    private final SalesDetailReportService salesDetailReportService;
    private final CashClosingReportService cashClosingReportService;
    private final int asyncThresholdRows;

    /**
     * Khởi tạo thành phần xử lý xuất báo cáo với các phụ thuộc cần dùng.
     *
     * @param exportRequestRepository repository truy cập yêu cầu xuất báo cáo
     * @param jasperReportService dịch vụ Jasper báo cáo được sử dụng
     * @param reportStorageService dịch vụ lưu trữ tệp báo cáo được sử dụng
     * @param objectMapper bộ ánh xạ dữ liệu Object
     * @param productRepository repository truy cập sản phẩm
     * @param productCatalogReportMapper bộ ánh xạ dữ liệu báo cáo danh mục sản phẩm
     * @param salesDetailReportService dịch vụ bảng kê chi tiết bán hàng
     */
    public ReportExportServiceImpl(
            ExportRequestRepository exportRequestRepository,
            JasperReportService jasperReportService,
            ReportStorageService reportStorageService,
            ObjectMapper objectMapper,
            ProductRepository productRepository,
            ProductCatalogReportMapper productCatalogReportMapper,
            SalesDetailReportService salesDetailReportService,
            CashClosingReportService cashClosingReportService,
            @Value("${app.report.export.async-threshold-rows}") int asyncThresholdRows) {
        this.exportRequestRepository = exportRequestRepository;
        this.jasperReportService = jasperReportService;
        this.reportStorageService = reportStorageService;
        this.objectMapper = objectMapper;
        this.productRepository = productRepository;
        this.productCatalogReportMapper = productCatalogReportMapper;
        this.salesDetailReportService = salesDetailReportService;
        this.cashClosingReportService = cashClosingReportService;
        this.asyncThresholdRows = asyncThresholdRows;
    }

    /**
     * Thực thi một job xuất báo cáo đang chờ xử lý và lưu trạng thái cuối cùng.
     * <p>
     * Method này bỏ qua job không tồn tại hoặc job không còn ở trạng thái chờ xử lý
     * để thông điệp RabbitMQ bị gửi lại không tạo ra file báo cáo trùng lặp.
     *
     * @param jobId mã định danh của job xuất báo cáo
     */
    @Override
    public void export(String jobId) {
        int claimed = exportRequestRepository.claimPending(
                jobId,
                ExportRequestStatus.PENDING.name(),
                ExportRequestStatus.RUNNING.name(),
                LocalDateTime.now());
        if (claimed == 0) {
            log.info("Skipping report export job because it was already claimed: jobId={}", jobId);
            return;
        }

        ExportRequest job = exportRequestRepository.findByIdWithRequestedBy(jobId).orElse(null);
        if (job == null) {
            log.warn("Claimed report export job no longer exists: jobId={}", jobId);
            return;
        }
        try {
            GeneratedReport generatedReport = generateReport(job);
            String filePath = reportStorageService.save(
                    generatedReport.bytes(),
                    generatedReport.folder(),
                    generatedReport.filename()
            );

            job.setFileUrl(filePath);
            job.setStatus(ExportRequestStatus.DONE.name());
            job.setCompletedAt(LocalDateTime.now());
            exportRequestRepository.save(job);
        } catch (Exception e) {
            log.error("Failed to export report job {}", jobId, e);
            job.setStatus(ExportRequestStatus.FAILED.name());
            job.setErrorMessage(limitError(e.getMessage()));
            job.setCompletedAt(LocalDateTime.now());
            exportRequestRepository.save(job);
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<GeneratedReportFile> exportProductCatalogIfSmall(ProductReportRequest request) {
        String status = normalizeFilter(request.status());
        String categoryId = normalizeFilter(request.categoryId());
        long total = productRepository.searchProductSummaries(null, categoryId, status, PageRequest.of(0, 1)).getTotalElements();
        if (total >= asyncThresholdRows) {
            return Optional.empty();
        }
        ProductCatalogReportDto data = productCatalogReportMapper.toReportDto(
                productRepository.findProductCatalogReport(status, categoryId, null, null), status, categoryId);
        return Optional.of(new GeneratedReportFile(
                jasperReportService.generateProductCatalogPdf(data), "bao-cao-san-pham.pdf", ReportFileFormat.PDF));
    }

    /**
     * Tạo nội dung báo cáo theo loại và bộ lọc của yêu cầu.
     *
     * @param job dữ liệu của yêu cầu Export
     * @return nội dung và siêu dữ liệu của báo cáo đã tạo sau khi xử lý
     */
    private GeneratedReport generateReport(ExportRequest job) {
        ReportType reportType = parseReportType(job.getReportType());
        return switch (reportType) {
            case PRODUCT_CATALOG -> new GeneratedReport(
                    jasperReportService.generateProductCatalogPdf(buildProductCatalogData(job)),
                    "product-catalog",
                    "product-catalog-" + job.getId() + ".pdf"
            );
            case SALES_DETAIL -> buildSalesDetailReport(job);
            case CASH_CLOSING -> buildCashClosingReport(job);
        };
    }

    private GeneratedReport buildCashClosingReport(ExportRequest job) {
        if (job.getBranch() == null) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
        ReportFileFormat format = parseFileFormat(job.getFileFormat());
        GeneratedReportFile file = cashClosingReportService.exportJob(job.getBranch().getId(), job.getFilters(), format);
        return new GeneratedReport(file.content(), "cash-closing",
                "chot-quy-" + job.getId() + "." + format.name().toLowerCase(java.util.Locale.ROOT));
    }

    private GeneratedReport buildSalesDetailReport(ExportRequest job) {
        if (job.getBranch() == null) {
            throw new BaseException(ErrorCode.REPORT_009);
        }
        ReportFileFormat format = parseFileFormat(job.getFileFormat());
        GeneratedReportFile file = salesDetailReportService.exportJob(
                job.getBranch().getId(), job.getFilters(), format);
        return new GeneratedReport(
                file.content(),
                "sales-detail",
                "sales-detail-" + job.getId() + "." + format.name().toLowerCase());
    }

    /**
     * Chuyển dữ liệu đầu vào thành báo cáo loại.
     *
     * @param reportType báo cáo loại
     * @return dữ liệu đầu vào thành báo cáo loại
     */
    private ReportType parseReportType(String reportType) {
        try {
            return ReportType.valueOf(reportType);
        } catch (Exception e) {
            throw new IllegalArgumentException("Unsupported report type: " + reportType);
        }
    }

    private ReportFileFormat parseFileFormat(String fileFormat) {
        try {
            return ReportFileFormat.valueOf(fileFormat);
        } catch (Exception e) {
            throw new BaseException(ErrorCode.REPORT_001);
        }
    }

    /**
     * Thực hiện query và lấy dữ liệu cho báo cáo.
     *
     * @param job job xuất báo cáo
     * @return dữ liệu báo cáo danh mục sản phẩm
     */
    private ProductCatalogReportDto buildProductCatalogData(ExportRequest job) {
        String status = normalizeFilter(readFilter(job.getFilters(), "status", null));
        String categoryId = normalizeFilter(readFilter(job.getFilters(), "categoryId", null));
        LocalDateTime fromDate = parseStartOfDay(readFilter(job.getFilters(), "fromDate", null));
        LocalDateTime toDate = parseExclusiveEndOfDay(readFilter(job.getFilters(), "toDate", null));
        validateDateRange(fromDate, toDate);
        List<ProductCatalogResult> products = productRepository.findProductCatalogReport(
                status, categoryId, fromDate, toDate);
        return productCatalogReportMapper.toReportDto(products, status, categoryId);
    }

    /**
     * Chuyển dữ liệu đầu vào thành Start Of Day.
     *
     * @param value giá trị
     * @return dữ liệu đầu vào thành Start Of Day
     */
    private LocalDateTime parseStartOfDay(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value).atStartOfDay();
    }

    /**
     * Chuyển dữ liệu đầu vào thành Exclusive End Of Day.
     *
     * @param value giá trị
     * @return dữ liệu đầu vào thành Exclusive End Of Day
     */
    private LocalDateTime parseExclusiveEndOfDay(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value).plusDays(1).atStartOfDay();
    }

    /**
     * Kiểm tra tính hợp lệ của ngày Range.
     *
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     */
    private void validateDateRange(LocalDateTime fromDate, LocalDateTime toDate) {
        LocalDate today = LocalDate.now();

        if (fromDate != null && toDate != null && !fromDate.isBefore(toDate)) {
            throw new BaseException(ErrorCode.REPORT_004);
        }
        if (fromDate != null && fromDate.toLocalDate().isAfter(today)) {
            throw new BaseException(ErrorCode.REPORT_005);
        }

        if (toDate != null && toDate.toLocalDate().minusDays(1).isAfter(today)) {
            throw new BaseException(ErrorCode.REPORT_006);
        }
        if (fromDate != null && toDate != null && java.time.Duration.between(fromDate, toDate).toDays() > Constants.MAX_REPORT_RANGE_DAYS) {
            throw new BaseException(ErrorCode.REPORT_007);
        }
    }

    /**
     * Đọc một field dạng chuỗi từ JSON filter được lưu trên job báo cáo.
     *
     * @param filters      JSON filter được gửi lên khi tạo job
     * @param field        tên field cần đọc
     * @param defaultValue giá trị mặc định khi filter thiếu hoặc không hợp lệ
     * @return giá trị của field hoặc {@code defaultValue}
     */
    private String readFilter(String filters, String field, String defaultValue) {
        if (filters == null || filters.isBlank()) {
            return defaultValue;
        }
        try {
            JsonNode node = objectMapper.readTree(filters).get(field);
            return node == null || node.isNull() ? defaultValue : node.asText(defaultValue);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Chuẩn hóa Filter trước khi sử dụng.
     *
     * @param value giá trị
     * @return Filter trước khi sử dụng
     */
    private String normalizeFilter(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        return value;
    }

    /**
     * Rút gọn thông báo lỗi trước khi lưu vào bản ghi export request.
     *
     * @param message thông báo gốc từ exception
     * @return thông báo không rỗng và không dài quá 500 ký tự
     */
    private String limitError(String message) {
        if (message == null || message.isBlank()) {
            return "Unknown error";
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    /**
     * Định nghĩa các thao tác nghiệp vụ nội dung và siêu dữ liệu của báo cáo đã tạo.
     *
     * @param bytes nội dung tệp dạng byte
     * @param folder thư mục chứa tệp
     * @param filename tên tệp
     */
    private record GeneratedReport(byte[] bytes, String folder, String filename) {
    }
}
