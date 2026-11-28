package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Dữ liệu chi nhánh trong phân hệ chấm công và lương được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceBranchResponse {
    private final String id;

    private final String code;

    private final String name;

    private final String timezone;

    private final List<String> permissions;
}
