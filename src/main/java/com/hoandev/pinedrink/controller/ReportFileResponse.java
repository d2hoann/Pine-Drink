package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import com.hoandev.pinedrink.utils.Constants;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;

/** Dựng phản hồi tải tệp dùng chung cho các API báo cáo. */
final class ReportFileResponse {

    private static final MediaType XLSX = MediaType.parseMediaType(Constants.XLSX_CONTENT_TYPE);

    private ReportFileResponse() {
    }

    /**
     * Trả tệp báo cáo dưới dạng tệp đính kèm.
     *
     * @param file tệp báo cáo đã tạo
     * @return phản hồi HTTP chứa nội dung tệp
     */
    static ResponseEntity<byte[]> of(GeneratedReportFile file) {
        return ResponseEntity.ok()
                .contentType(file.format() == ReportFileFormat.PDF ? MediaType.APPLICATION_PDF : XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.filename(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(file.content());
    }
}
