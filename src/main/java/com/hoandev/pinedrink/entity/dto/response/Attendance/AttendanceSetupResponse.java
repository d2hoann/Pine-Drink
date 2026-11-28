package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Dữ liệu thiết lập chấm công và lương của chi nhánh được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceSetupResponse {
    private final List<AttendanceEmployeeResponse> employees;

    private final List<AttendanceShiftResponse> shifts;

    private final List<AttendanceAccountResponse> accounts;

    private final List<AttendanceRateResponse> rates;

    private final List<AttendanceSymbolResponse> symbols;
}
