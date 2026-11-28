package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Dữ liệu nhân viên chấm công được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceEmployeeResponse {
    private final String id;

    private final String accountId;

    private final String name;

    private final String externalCode;
}
