package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Dữ liệu tài khoản có thể gán làm nhân viên chấm công được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceAccountResponse {
    private final String id;

    private final String name;
}
