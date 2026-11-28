package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.AttendancePeriodStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dữ liệu kỳ chấm công được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendancePeriodResponse {
    private final String id;

    private final String branchId;

    private final LocalDate month;

    private final AttendancePeriodStatus status;

    private final LocalDateTime closedAt;

    private final String closedBy;
}
