package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/** Dữ liệu dòng lương của nhân viên được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class PayrollLineResponse {
    private final String id;

    private final String employeeId;

    private final String employeeName;

    private final String employeeCode;

    private final int workMinutes;

    private final BigDecimal hourlyRate;

    private final BigDecimal workAmount;

    private final BigDecimal allowance;

    private final BigDecimal total;

    private final int paidMinutes;
    private final int overtimeMinutes;
    private final BigDecimal overtimeAmount;
}
