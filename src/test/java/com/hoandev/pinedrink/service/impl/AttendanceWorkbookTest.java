package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.exception.BaseException;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/** Kiểm tra bộ đọc Excel và khả năng dùng tệp mẫu được đóng gói để nhập chấm công. */
class AttendanceWorkbookTest {
    /**
     * Kiểm tra đọc ô ngày, giờ và mã dạng văn bản từ Excel.
     *
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    @Test
    void readsExcelDatesAndTimesAndPreservesTextCodes() throws Exception {
        var file = spreadsheet(List.of(
                new Object[]{"001", LocalDate.of(2026, 11, 5), "toI", 17.0 / 24, 22.0 / 24, 15, "WORKED"},
                new Object[]{"001", "06/11/2026", "TOI", "", "", 0, "ABSENT"},
                new Object[]{1, "2026-11-06", "TOI", "17:00", "22:00", 0, "WORKED"}
        ));
        var rows = new AttendanceWorkbook().read(file, AttendanceMode.HOUR);

        assertThat(rows).hasSize(3);
        assertThat(rows.get(0).employeeCode()).isEqualTo("001");
        assertThat(rows.get(0).shiftCode()).isEqualTo("TOI");
        assertThat(rows.get(0).date()).isEqualTo(LocalDate.of(2026, 11, 5));
        assertThat(rows.get(0).in()).isEqualTo(LocalTime.of(17, 0));
        assertThat(rows.get(1).status()).isEqualTo(AttendanceEntryStatus.ABSENT);
        assertThat(rows.get(2).error()).contains("văn bản");
    }

    /**
     * Kiểm tra tệp mẫu đóng gói có thể điền và đọc lại.
     *
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    @ParameterizedTest
    @EnumSource(AttendanceMode.class)
    void packagedTemplateCanBeFilledAndImported(AttendanceMode mode) throws Exception {
        var reader = new AttendanceWorkbook();
        boolean hourly = mode == AttendanceMode.HOUR;
        String filename = hourly ? "cham-cong-theo-gio.xlsx" : "cham-cong-theo-buoi.xlsx";
        var template = new ClassPathResource("templates/attendance/" + filename);
        var empty = new MockMultipartFile("file", filename, "application/octet-stream", template.getContentAsByteArray());
        assertThatThrownBy(() -> reader.read(empty, mode)).isInstanceOf(BaseException.class)
                .hasMessageContaining("chưa có dòng");

        try (var input = template.getInputStream(); var workbook = new XSSFWorkbook(input);
             var bytes = new ByteArrayOutputStream()) {
            var sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo(hourly ? "Theo giờ" : "Theo buổi");
            assertThat(workbook.getSheet("Hướng dẫn")).isNotNull();
            assertThat(sheet.getPaneInformation().isFreezePane()).isTrue();
            var row = sheet.getRow(1);
            assertThat(row.getCell(0).getCellStyle().getDataFormatString()).isEqualTo("@");
            assertThat(sheet.getRow(2000).getCell(0).getCellStyle().getDataFormatString()).isEqualTo("@");
            assertThat(row.getCell(1).getCellStyle().getDataFormatString()).isEqualTo("dd/mm/yyyy");
            List<String> values = hourly
                    ? List.of("001", "2026-11-05", "SANG", "08:00", "12:00", "0", "WORKED", "DEMO-CC")
                    : List.of("001", "2026-11-05", "SANG", "NC", "DEMO-CC");
            for (int index = 0; index < values.size(); index++) {
                row.getCell(index).setCellValue(values.get(index));
            }
            row.getCell(1).setCellValue(LocalDate.of(2026, 11, 5));
            if (hourly) {
                assertThat(row.getCell(3).getCellStyle().getDataFormatString()).isEqualTo("hh:mm");
                assertThat(sheet.getDataValidations()).hasSize(1);
                row.getCell(3).setCellValue(8.0 / 24);
                row.getCell(4).setCellValue(12.0 / 24);
                row.getCell(5).setCellValue(0);
            }
            workbook.write(bytes);
            var filled = new MockMultipartFile("file", filename, "application/octet-stream", bytes.toByteArray());
            assertThat(reader.read(filled, mode)).singleElement().satisfies(entry -> {
                assertThat(entry.error()).isNull();
                assertThat(entry.employeeCode()).isEqualTo("001");
                assertThat(entry.branchCode()).isEqualTo("DEMO-CC");
                assertThat(entry.date()).isEqualTo(LocalDate.of(2026, 11, 5));
                assertThat(entry.in()).isEqualTo(hourly ? LocalTime.of(8, 0) : null);
                assertThat(entry.symbolCode()).isEqualTo(hourly ? null : "NC");
            });
        }
    }

    /**
     * Tạo bảng tính trong bộ nhớ để cung cấp dữ liệu cho kiểm tra nhập Excel.
     *
     * @param rows các dòng dữ liệu đầu vào
     * @return bảng tính trong bộ nhớ để cung cấp dữ liệu cho kiểm tra nhập Excel
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    static MockMultipartFile spreadsheet(List<Object[]> rows) throws Exception {
        return spreadsheet(AttendanceWorkbook.HEADERS, rows);
    }

    /**
     * Tạo bảng tính trong bộ nhớ để cung cấp dữ liệu cho kiểm tra nhập Excel.
     *
     * @param headers các cột hoặc header dùng trong thao tác
     * @param rows các dòng dữ liệu đầu vào
     * @return bảng tính trong bộ nhớ để cung cấp dữ liệu cho kiểm tra nhập Excel
     * @throws Exception nếu thao tác phát sinh lỗi cần chuyển cho bên gọi
     */
    static MockMultipartFile spreadsheet(List<String> headers, List<Object[]> rows) throws Exception {
        try (var workbook = new XSSFWorkbook(); var bytes = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet();
            var header = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                header.createCell(i).setCellValue(headers.get(i));
            }
            for (Object[] values : rows) {
                var row = sheet.createRow(sheet.getLastRowNum() + 1);
                for (int i = 0; i < values.length; i++) {
                    var cell = row.createCell(i);
                    if (values[i] instanceof Number number) cell.setCellValue(number.doubleValue());
                    else if (values[i] instanceof LocalDate date) cell.setCellValue(date);
                    else cell.setCellValue(values[i].toString());
                }
            }
            workbook.write(bytes);
            return new MockMultipartFile("file", "attendance.xlsx", "application/octet-stream", bytes.toByteArray());
        }
    }
}
