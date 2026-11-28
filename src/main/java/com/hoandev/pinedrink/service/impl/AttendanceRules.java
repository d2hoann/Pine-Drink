package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.AttendanceEntry;
import com.hoandev.pinedrink.entity.AttendanceShift;
import com.hoandev.pinedrink.entity.AttendanceSymbol;
import com.hoandev.pinedrink.entity.dto.request.Attendance.SaveAttendanceEntryRequest;
import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;

/**
 * Áp dụng quy tắc chấm công theo giờ hoặc theo buổi và lưu lại các giá trị dùng để tổng hợp công, tính lương.
 */
final class AttendanceRules {

    /** Ngăn việc khởi tạo trực tiếp lớp tiện ích. */
    private AttendanceRules() {
    }

    /**
     * Kiểm tra dữ liệu đầu vào và tính công theo giờ hoặc theo buổi trước khi lưu dòng công.
     *
     * @param entry dòng công đang xử lý
     * @param request dữ liệu để lưu dòng chấm công của nhân viên theo ngày và ca
     * @param symbol ký hiệu công đã tra cứu
     */
    static void apply(AttendanceEntry entry, SaveAttendanceEntryRequest request, AttendanceSymbol symbol) {
        LocalDate month = entry.getPeriod().getPeriodMonth();
        if (!YearMonth.from(month).equals(YearMonth.from(request.getWorkDate()))) {
            throw invalid("Ngày làm nằm ngoài kỳ công đã chọn.");
        }

        // Nếu yêu cầu sửa ca theo buổi bỏ qua số phút làm thêm, giữ lại số phút đã lưu.
        int sessionOvertime = request.getSessionOvertimeMinutes() != null
                ? request.getSessionOvertimeMinutes() : entry.getOvertimeMinutes();
        entry.setWorkDate(request.getWorkDate());
        entry.setMode(request.getMode());
        entry.setInTime(request.getInTime());
        entry.setOutTime(request.getOutTime());
        entry.setBreakMinutes((short) request.getBreakMinutes());
        entry.setWorkMinutes((short) 0);
        entry.setPaidMinutes((short) 0);
        entry.setLateMinutes((short) 0);
        entry.setEarlyMinutes((short) 0);
        entry.setOvertimeMinutes((short) 0);
        entry.setOvertimePercent((short) 100);
        entry.setStatus(request.getStatus());
        entry.setSessionUnits(BigDecimal.ZERO);
        entry.setSymbolCode(null);
        entry.setSymbolName(null);

        if (request.getMode() == AttendanceMode.SESSION) {
            requireNoTimes(request, "Chấm công theo buổi không nhận giờ vào, giờ ra hoặc phút nghỉ.");
            applySession(entry, symbol, sessionOvertime);
        } else {
            if (request.getSessionOvertimeMinutes() != null) {
                throw invalid("Chấm công theo giờ tự tính làm thêm từ giờ vào và giờ ra.");
            }
            if (request.getSymbolCode() != null) {
                throw invalid("Ký hiệu chấm công chỉ dùng cho bảng theo buổi.");
            }
            if (request.getStatus() == AttendanceEntryStatus.ABSENT) {
                requireNoTimes(request, "Ca vắng phải để trống giờ vào/ra và phút nghỉ bằng 0.");
            } else {
                applyHours(entry);
            }
        }
    }

    /**
     * Chặn các giá trị giờ vào, giờ ra hoặc nghỉ ở chế độ chỉ chấp nhận ký hiệu công.
     *
     * @param request dữ liệu để lưu dòng chấm công của nhân viên theo ngày và ca
     * @param message thông báo
     */
    private static void requireNoTimes(SaveAttendanceEntryRequest request, String message) {
        if (request.getInTime() != null || request.getOutTime() != null || request.getBreakMinutes() != 0) {
            throw invalid(message);
        }
    }

    /**
     * Quy đổi ký hiệu buổi theo thời lượng ca, tỷ lệ lương và thời gian làm thêm.
     *
     * @param entry dòng công đang xử lý
     * @param symbol ký hiệu công đã tra cứu
     * @param overtime số phút làm thêm
     */
    private static void applySession(AttendanceEntry entry, AttendanceSymbol symbol, int overtime) {
        AttendanceShift shift = entry.getShift();
        int minutesToMidnight = 24 * 60 - shift.getEndTime().toSecondOfDay() / 60;
        if (overtime < 0 || overtime >= minutesToMidnight || (overtime > 0 && !symbol.isWorked())) {
            throw invalid("Chỉ ghi làm thêm cho ký hiệu có làm và giờ kết thúc phải trong cùng ngày.");
        }
        // Quy đổi số buổi theo giờ chuẩn của ca, rồi áp tỷ lệ hưởng lương của ký hiệu.
        short minutes = BigDecimal.valueOf(standardMinutes(shift)).multiply(symbol.getSessionUnits())
                .setScale(0, RoundingMode.HALF_UP).shortValueExact();
        short paid = BigDecimal.valueOf(minutes).multiply(BigDecimal.valueOf(symbol.getPaidPercent(), 2))
                .setScale(0, RoundingMode.HALF_UP).shortValueExact();
        entry.setSymbolCode(symbol.getCode());
        entry.setSymbolName(symbol.getName());
        entry.setSessionUnits(symbol.getSessionUnits());
        entry.setStatus(symbol.isWorked() ? AttendanceEntryStatus.WORKED : AttendanceEntryStatus.ABSENT);
        entry.setWorkMinutes(symbol.isWorked() ? (short) (minutes + overtime) : 0);
        entry.setPaidMinutes((short) (paid + overtime));
        if (overtime > 0) {
            entry.setOvertimeMinutes((short) overtime);
            entry.setOvertimePercent(shift.getOvertimePercent());
        }
        // Khi kiểm tra trùng giờ, ca chiếm cả khung giờ đã chọn dù chỉ tính công một phần buổi.
        if (symbol.isWorked() || paid > 0) {
            entry.setInTime(shift.getStartTime());
            entry.setOutTime(shift.getEndTime().plusMinutes(overtime));
        }
    }

    /**
     * Tính phút công thực tế, phút hưởng lương, đi trễ, về sớm và tăng ca từ giờ vào ra.
     *
     * @param entry dòng công đang xử lý
     */
    private static void applyHours(AttendanceEntry entry) {
        int duration = durationMinutes(entry.getInTime(), entry.getOutTime());
        if (entry.getBreakMinutes() < 0 || entry.getBreakMinutes() >= duration) {
            throw invalid("Số phút nghỉ phải từ 0 và nhỏ hơn thời lượng ca.");
        }
        AttendanceShift shift = entry.getShift();
        short minutes = (short) (duration - entry.getBreakMinutes());
        entry.setWorkMinutes(minutes);
        entry.setPaidMinutes(minutes);
        entry.setLateMinutes(outsideGrace(shift.getStartTime(), entry.getInTime(), shift.getGraceMinutes()));
        entry.setEarlyMinutes(outsideGrace(entry.getOutTime(), shift.getEndTime(), shift.getGraceMinutes()));
        if (shift.getOvertimeThresholdMinutes() != null) {
            int overtime = Math.max(0, minutes - standardMinutes(shift) - shift.getOvertimeThresholdMinutes());
            entry.setOvertimeMinutes((short) overtime);
            entry.setOvertimePercent(shift.getOvertimePercent());
        }
    }

    /**
     * Tính số phút chuẩn của ca sau khi trừ thời gian nghỉ.
     *
     * @param shift ca làm được áp dụng
     * @return số phút được tính
     */
    private static int standardMinutes(AttendanceShift shift) {
        return durationMinutes(shift.getStartTime(), shift.getEndTime()) - shift.getStandardBreakMinutes();
    }

    /**
     * Chỉ ghi nhận chênh lệch vượt quá dung sai được cấu hình trên ca.
     *
     * @param from mốc bắt đầu
     * @param to mốc kết thúc
     * @param graceMinutes số phút dung sai của ca
     * @return số phút được tính
     */
    private static short outsideGrace(LocalTime from, LocalTime to, int graceMinutes) {
        long minutes = Duration.between(from, to).toMinutes();
        // Nếu vượt dung sai, ghi toàn bộ số phút lệch.
        return (short) (minutes > graceMinutes ? minutes : 0);
    }

    /**
     * Tính thời lượng theo phút cho hai mốc trong cùng ngày. Giờ ra phải sau giờ vào và cả hai mốc chỉ được ghi
     * đến phút.
     *
     * @param in giờ vào ca
     * @param out giờ ra ca
     * @return số phút được tính
     */
    static int durationMinutes(LocalTime in, LocalTime out) {
        if (in == null || out == null) {
            throw invalid("Cần nhập đủ giờ vào và giờ ra.");
        }
        if (in.getSecond() != 0 || out.getSecond() != 0 || in.getNano() != 0 || out.getNano() != 0) {
            throw invalid("Giờ vào/ra chỉ ghi đến phút.");
        }
        if (!out.isAfter(in)) {
            throw invalid("Giờ ra phải sau giờ vào trong cùng ngày.");
        }
        return (int) Duration.between(in, out).toMinutes();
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
