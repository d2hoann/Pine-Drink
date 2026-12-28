package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Đọc tệp Excel chấm công theo chế độ đã chọn, giữ mã dạng văn bản và ghi nhận lỗi theo số dòng. */
@Component
class AttendanceWorkbook {
    static final List<String> HEADERS = List.of(
            "employee_code", "work_date", "shift_code", "check_in", "check_out", "break_minutes", "status", "branch_code");
    static final List<String> SESSION_HEADERS = List.of("employee_code", "work_date", "shift_code", "symbol_code", "branch_code");
    static final List<String> HOUR_LABELS = List.of(
            "Mã nhân viên", "Ngày làm", "Mã ca", "Giờ vào", "Giờ ra", "Phút nghỉ", "Trạng thái", "Mã chi nhánh");
    static final List<String> SESSION_LABELS = List.of("Mã nhân viên", "Ngày làm", "Mã ca", "Ký hiệu công", "Mã chi nhánh");
    /** Mã nhân viên của các dòng ví dụ có sẵn trong tệp mẫu, không phải dữ liệu thật. */
    private static final Set<String> SAMPLE_EMPLOYEE_CODES = Set.of("NV-MAU-01", "NV-MAU-02", "NV-MAU-03");
    private static final int MAX_ROWS = 2_000;
    private static final long MAX_BYTES = 3L * 1024 * 1024;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("H:mm[:ss]").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Định nghĩa các thao tác nghiệp vụ dòng chấm công đọc từ Excel.
     *
     * @param number số thứ tự
     * @param employeeCode mã nhân viên chấm công
     * @param shiftCode mã ca
     * @param branchCode mã chi nhánh
     * @param date ngày cần xử lý
     * @param in giờ vào ca
     * @param out giờ ra ca
     * @param breakMinutes số phút nghỉ giữa ca
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param symbolCode mã ký hiệu công
     * @param error lỗi API
     */
    record SourceRow(int number, String employeeCode, String shiftCode, String branchCode, LocalDate date, LocalTime in,
                     LocalTime out, int breakMinutes, AttendanceEntryStatus status, String symbolCode, String error) {}

    /**
     * Đọc tệp Excel theo chế độ công, kiểm tra dung lượng và chuyển các dòng thành dữ liệu nhập.
     *
     * @param file tệp Excel chấm công cần kiểm tra
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return danh sách chấm công Workbook thỏa các điều kiện yêu cầu
     */
    List<SourceRow> read(MultipartFile file, AttendanceMode mode) {
        if (file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw invalid("Chọn tệp .xlsx có dữ liệu và dung lượng tối đa 3 MB.");
        }
        try (InputStream input = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            return readSheet(workbook, mode);
        } catch (BaseException ex) {
            throw ex;
        } catch (IOException | RuntimeException ex) {
            throw invalid("Không đọc được tệp .xlsx. Hãy lưu lại bằng mẫu Pine Drink.");
        }
    }

    /**
     * Kiểm tra hàng tiêu đề và đọc các dòng có dữ liệu trong trang tính đầu tiên.
     *
     * @param workbook tệp bảng tính Excel đã mở
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @return danh sách chấm công Workbook thỏa các điều kiện yêu cầu
     */
    private List<SourceRow> readSheet(XSSFWorkbook workbook, AttendanceMode mode) {
        if (workbook.getNumberOfSheets() == 0) {
            throw invalid("Tệp chưa có bảng chấm công.");
        }
        Sheet sheet = workbook.getSheetAt(0);
        Row header = sheet.getRow(0);
        List<String> headers = mode == AttendanceMode.SESSION ? SESSION_HEADERS : HEADERS;
        List<String> labels = mode == AttendanceMode.SESSION ? SESSION_LABELS : HOUR_LABELS;
        int[] columns = new int[headers.size()];
        Arrays.fill(columns, -1);
        if (header != null) {
            for (Cell cell : header) {
                if (cell.getCellType() != CellType.STRING) continue;
                String name = normalizeLabel(cell.getStringCellValue());
                for (int index = 0; index < headers.size(); index++) {
                    if (name.equals(normalizeLabel(headers.get(index))) || name.equals(normalizeLabel(labels.get(index)))) {
                        if (columns[index] >= 0) throw invalid("Cột " + labels.get(index) + " bị trùng. Mỗi cột chỉ được xuất hiện một lần.");
                        columns[index] = cell.getColumnIndex();
                    }
                }
            }
        }
        List<String> missing = new ArrayList<>();
        for (int index = 0; index < headers.size() - 1; index++) {
            if (columns[index] < 0) missing.add(labels.get(index));
        }
        if (!missing.isEmpty()) throw invalid("Thiếu cột: " + String.join(", ", missing) + ". Hãy tải mẫu Excel để đối chiếu.");
        List<SourceRow> rows = new ArrayList<>();
        boolean hasSample = false;
        for (Row row : sheet) {
            if (row.getRowNum() == 0 || !hasData(row, columns)) {
                continue;
            }
            if (isSample(row.getCell(columns[0]))) {
                hasSample = true;
                continue;
            }
            if (rows.size() == MAX_ROWS) {
                throw invalid("Mỗi tệp được nhập tối đa 2.000 dòng công.");
            }
            rows.add(readRow(row, mode, columns));
        }
        if (rows.isEmpty()) {
            throw invalid(hasSample
                    ? "Tệp mới chỉ có các dòng ví dụ. Hãy điền dữ liệu chấm công từ dòng trống bên dưới rồi chọn lại tệp."
                    : "Tệp chưa có dòng chấm công.");
        }
        return rows;
    }

    /**
     * Đọc một dòng theo bộ cột của chế độ công và giữ số dòng gốc để báo lỗi.
     *
     * @param row dòng dữ liệu cần đọc hoặc đối chiếu
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @param columns vị trí các cột đã đối chiếu theo tên
     * @return dòng chấm công đọc từ Excel sau khi xử lý
     */
    private SourceRow readRow(Row row, AttendanceMode mode, int[] columns) {
        int number = row.getRowNum() + 1;
        String employee = null;
        String shift = null;
        try {
            employee = code(row.getCell(columns[0]));
            shift = code(row.getCell(columns[2]));
            if (employee.isBlank() || shift.isBlank()) {
                throw new IllegalArgumentException("Cần mã nhân viên và mã ca.");
            }
            int branchColumn = columns[columns.length - 1];
            String branchCode = branchColumn < 0 ? "" : code(row.getCell(branchColumn));
            LocalDate workDate = date(row.getCell(columns[1]));
            if (mode == AttendanceMode.SESSION) {
                String symbolCode = code(row.getCell(columns[3]));
                if (symbolCode.isBlank() || symbolCode.length() > 20) {
                    throw new IllegalArgumentException("Ký hiệu chấm công phải có từ 1 đến 20 ký tự.");
                }
                return new SourceRow(number, employee, shift, branchCode, workDate, null, null, 0,
                        AttendanceEntryStatus.WORKED, symbolCode, null);
            }
            String status = normalizeLabel(text(row.getCell(columns[6])));
            if (!List.of("", "worked", "colam", "absent", "vang").contains(status)) {
                throw new IllegalArgumentException("Trạng thái phải là Có làm hoặc Vắng. Có thể để trống nếu có làm.");
            }
            return new SourceRow(number, employee, shift, branchCode, workDate,
                    time(row.getCell(columns[3]), "Giờ vào"), time(row.getCell(columns[4]), "Giờ ra"), breakMinutes(row.getCell(columns[5])),
                    List.of("absent", "vang").contains(status) ? AttendanceEntryStatus.ABSENT : AttendanceEntryStatus.WORKED, null, null);
        } catch (IllegalArgumentException ex) {
            return new SourceRow(number, employee, shift, null, null, null, null, 0, null, null, ex.getMessage());
        }
    }

    /**
     * Kiểm tra dòng Excel có chứa dữ liệu trong vùng cột được đọc.
     *
     * @param row dòng dữ liệu cần đọc hoặc đối chiếu
     * @param columns vị trí các cột đã đối chiếu theo tên
     * @return {@code true} nếu điều kiện kiểm tra được đáp ứng
     */
    private static boolean hasData(Row row, int[] columns) {
        for (int column : columns) {
            if (column < 0) continue;
            Cell cell = row.getCell(column);
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && (cell.getCellType() != CellType.STRING || !cell.getStringCellValue().isBlank())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Nhận biết dòng ví dụ của tệp mẫu để không đưa vào dữ liệu chấm công.
     *
     * @param employeeCell ô mã nhân viên
     * @return {@code true} nếu là dòng ví dụ
     */
    private static boolean isSample(Cell employeeCell) {
        return employeeCell != null && employeeCell.getCellType() == CellType.STRING
                && SAMPLE_EMPLOYEE_CODES.contains(normalizeCode(employeeCell.getStringCellValue()));
    }

    /**
     * Đọc mã dưới dạng văn bản để giữ nguyên số không ở đầu.
     *
     * @param cell ô Excel cần đọc
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    private static String code(Cell cell) {
        // Đọc mã dạng văn bản để giữ số 0 ở đầu.
        String value = text(cell);
        if (value.length() > 50) {
            throw new IllegalArgumentException("Mã không được dài quá 50 ký tự.");
        }
        return normalizeCode(value);
    }

    /**
     * Đọc giá trị văn bản từ ô Excel.
     *
     * @param cell ô Excel cần đọc
     * @return giá trị văn bản từ ô Excel
     */
    private static String text(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return "";
        }
        if (cell.getCellType() != CellType.STRING) {
            throw new IllegalArgumentException("Mã và trạng thái phải ở định dạng văn bản, không dùng công thức.");
        }
        return cell.getStringCellValue().trim();
    }

    /**
     * Đọc ngày làm từ ô ngày Excel hoặc chuỗi theo định dạng được hỗ trợ.
     *
     * @param cell ô Excel cần đọc
     * @return ngày làm từ ô ngày Excel hoặc chuỗi theo định dạng được hỗ trợ
     */
    private static LocalDate date(Cell cell) {
        try {
            if (cell != null && cell.getCellType() == CellType.NUMERIC) {
                if (cell.getNumericCellValue() < 1 || cell.getNumericCellValue() % 1 != 0) {
                    throw new IllegalArgumentException();
                }
                return cell.getLocalDateTimeCellValue().toLocalDate();
            }
            String value = text(cell);
            return value.contains("/") ? LocalDate.parse(value, DAY) : LocalDate.parse(value);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Ngày làm phải có dạng yyyy-MM-dd hoặc dd/MM/yyyy.");
        }
    }

    /**
     * Đọc giờ vào ra từ ô giờ Excel hoặc chuỗi giờ được hỗ trợ.
     *
     * @param cell ô Excel cần đọc
     * @param label nhãn hiển thị
     * @return giờ vào ra từ ô giờ Excel hoặc chuỗi giờ được hỗ trợ
     */
    private static LocalTime time(Cell cell, String label) {
        try {
            if (cell != null && cell.getCellType() == CellType.NUMERIC) {
                // Excel lưu giờ bằng phần lẻ của một ngày.
                double minutes = cell.getNumericCellValue() * 1440;
                long rounded = Math.round(minutes);
                if (rounded < 0 || rounded >= 1440 || Math.abs(minutes - rounded) > 0.00001) {
                    throw new IllegalArgumentException();
                }
                return LocalTime.ofSecondOfDay(rounded * 60);
            }
            String value = text(cell);
            if (value.isEmpty()) {
                return null;
            }
            LocalTime time = LocalTime.parse(value, CLOCK);
            if (time.getSecond() != 0) {
                throw new IllegalArgumentException();
            }
            return time;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(label + " phải có dạng HH:mm, chính xác đến phút.");
        }
    }

    /**
     * Đọc thời gian nghỉ theo số phút từ ô Excel.
     *
     * @param cell ô Excel cần đọc
     * @return số phút được tính
     */
    private static int breakMinutes(Cell cell) {
        try {
            if (cell != null && cell.getCellType() == CellType.NUMERIC) {
                return java.math.BigDecimal.valueOf(cell.getNumericCellValue()).intValueExact();
            }
            String value = text(cell);
            return value.isEmpty() ? 0 : Integer.parseInt(value);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Số phút nghỉ phải là số nguyên.");
        }
    }

    /**
     * Chuẩn hóa mã trước khi đối chiếu dữ liệu.
     *
     * @param value giá trị
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    static String normalizeCode(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeLabel(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd').replaceAll("[^a-z0-9]", "");
    }

    /**
     * Tạo lỗi nghiệp vụ cho dữ liệu không hợp lệ.
     *
     * @param message thông báo
     * @return lỗi nghiệp vụ cho dữ liệu không hợp lệ
     */
    private static BaseException invalid(String message) {
        return new BaseException(ErrorCode.ATTENDANCE_400, message);
    }
}
