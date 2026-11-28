package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/** Dữ liệu rút gọn của chấm công dùng khi hiển thị danh sách. */
@Getter
@AllArgsConstructor
public class AttendanceSummaryResponse {
    private final String employeeId;

    private final String employeeName;

    private final String externalCode;

    private final int workedShifts;

    private final int absentShifts;

    private final int workMinutes;

    private final BigDecimal sessionUnits;
    private final int hourlyMinutes;
    private final int paidMinutes;
    private final int lateMinutes;
    private final int earlyMinutes;
    private final int overtimeMinutes;
}
