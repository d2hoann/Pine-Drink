package com.hoandev.pinedrink.service;

import java.util.Collection;
import java.util.Map;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportDto;
import com.hoandev.pinedrink.entity.dto.report.SalesDetailReportDto;
import com.hoandev.pinedrink.entity.dto.report.CashClosingReportDto;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;

/**
 * Service dùng để render các template JasperReports.
 * <p>
 * Service này chuyển các DTO báo cáo đã hợp lệ thành file nhị phân. Service
 * không quyết định file được lưu ở đâu hoặc job được đưa vào queue như thế nào.
 */
public interface JasperReportService {

    /**
     * Sinh file PDF danh mục sản phẩm.
     *
     * @param data danh sách sản phẩm đã map cho Jasper template
     * @return nội dung PDF dạng byte
     */
    byte[] generateProductCatalogPdf(ProductCatalogReportDto data);

    /**
     * Sinh bảng kê chi tiết bán hàng bằng Jasper.
     *
     * @param data dữ liệu đã chuẩn hóa cho mẫu báo cáo
     * @param format định dạng PDF hoặc XLSX
     * @return nội dung tệp dạng byte
     */
    byte[] generateSalesDetail(SalesDetailReportDto data, ReportFileFormat format);

    /** Sinh biên bản hoặc bảng kê chốt quỹ dưới dạng PDF hoặc XLSX. */
    byte[] generateCashClosing(CashClosingReportDto data, ReportFileFormat format);

    /**
     * Dựng báo cáo dạng bảng từ mẫu Jasper.
     *
     * @param template đường dẫn mẫu trong classpath
     * @param params tham số của mẫu
     * @param rows các dòng dữ liệu
     * @param format định dạng PDF hoặc XLSX
     * @return nội dung tệp báo cáo
     */
    byte[] generateTable(String template, Map<String, Object> params, Collection<?> rows, ReportFileFormat format);
}
