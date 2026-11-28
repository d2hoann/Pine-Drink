package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Dữ liệu dữ liệu chấm công và lương theo tháng được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceMonthResponse {
    private final AttendancePeriodResponse period;

    private final List<AttendanceEntryResponse> entries;

    private final List<AttendanceSummaryResponse> summary;

    private final PayrollResponse payroll;
}
