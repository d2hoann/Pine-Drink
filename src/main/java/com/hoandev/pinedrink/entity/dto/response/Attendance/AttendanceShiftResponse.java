package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalTime;

/** Dữ liệu ca làm việc được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceShiftResponse {
    private final String id;

    private final String code;

    private final String name;

    private final String externalCode;

    private final LocalTime startTime;

    private final LocalTime endTime;

    private final int standardBreakMinutes;
    private final int graceMinutes;
    private final Integer overtimeThresholdMinutes;
    private final int overtimePercent;
}
