package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.AttendancePeriodStatus;
import com.hoandev.pinedrink.entity.enums.PayrollStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Một dòng trong danh sách bảng chấm công và bảng lương theo tháng.
 *
 * @param id định danh kỳ công
 * @param branchId định danh chi nhánh
 * @param branchCode mã chi nhánh
 * @param branchName tên chi nhánh
 * @param month ngày đầu tháng của kỳ công
 * @param status trạng thái kỳ công
 * @param closedAt thời điểm chốt công
 * @param closedBy người chốt công
 * @param attendance số liệu công, rỗng nếu không có quyền xem công
 * @param payroll bảng lương của kỳ, rỗng nếu chưa lập hoặc không có quyền xem lương
 */
public record AttendancePeriodOverviewResponse(
        String id, String branchId, String branchCode, String branchName, LocalDate month,
        AttendancePeriodStatus status, LocalDateTime closedAt, String closedBy,
        AttendanceTotals attendance, PayrollTotals payroll) {

    /** Số liệu công cộng dồn của cả kỳ. */
    public record AttendanceTotals(long employees, long shifts, long absentShifts, long workMinutes,
                                   long paidMinutes, long overtimeMinutes) {
        public static final AttendanceTotals EMPTY = new AttendanceTotals(0, 0, 0, 0, 0, 0);
    }

    /** Số tiền phải trả và đã trả của bảng lương. */
    public record PayrollTotals(String id, PayrollStatus status, LocalDateTime confirmedAt, String confirmedBy,
                                long employees, BigDecimal total, BigDecimal paid) {
    }
}
