package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceImportStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

/** Dữ liệu kết quả kiểm tra từng dòng Excel được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceImportRowResponse {
    private final int row;

    private final String employeeCode;

    private final String shiftCode;

    private final LocalDate workDate;

    private final LocalTime inTime;

    private final LocalTime outTime;

    private final int breakMinutes;

    private final AttendanceEntryStatus entryStatus;

    private final AttendanceImportStatus status;

    private final String message;

    private final String symbolCode;
}
