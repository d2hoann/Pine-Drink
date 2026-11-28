package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dữ liệu đơn giá lương theo giờ được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceRateResponse {
    private final String employeeId;

    private final LocalDate effectiveMonth;

    private final BigDecimal hourlyRate;
}
