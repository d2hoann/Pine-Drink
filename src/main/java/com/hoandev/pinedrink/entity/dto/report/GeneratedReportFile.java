package com.hoandev.pinedrink.entity.dto.report;

import com.hoandev.pinedrink.entity.enums.ReportFileFormat;

/**
 * Nội dung cùng tên và định dạng của tệp báo cáo đã sinh.
 *
 * @param content dữ liệu nhị phân của tệp
 * @param filename tên tệp đề xuất khi tải xuống
 * @param format định dạng báo cáo
 */
public record GeneratedReportFile(byte[] content, String filename, ReportFileFormat format) {
}
