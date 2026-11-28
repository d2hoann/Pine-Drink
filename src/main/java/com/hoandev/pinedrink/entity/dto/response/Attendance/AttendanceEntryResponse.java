package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.AttendanceEntrySource;
import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Dữ liệu dòng chấm công của nhân viên theo ngày và ca được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceEntryResponse {
    private final String id;

    private final String employeeId;

    private final String employeeName;

    private final String externalCode;

    private final String shiftId;

    private final String shiftName;

    private final LocalDate workDate;

    private final LocalTime inTime;

    private final LocalTime outTime;

    private final int breakMinutes;

    private final int workMinutes;

    private final AttendanceEntryStatus status;

    private final AttendanceEntrySource source;

    private final String reason;

    private final String updatedBy;

    private final LocalDateTime updatedAt;

    private final AttendanceMode mode;
    private final String symbolCode;
    private final String symbolName;
    private final BigDecimal sessionUnits;
    private final int paidMinutes;
    private final int lateMinutes;
    private final int earlyMinutes;
    private final int overtimeMinutes;
}
