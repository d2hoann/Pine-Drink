package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Dữ liệu kết quả nhập bảng chấm công Excel được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceImportResponse {
    private final List<AttendanceImportRowResponse> rows;

    private final long newCount;

    private final long duplicateCount;

    private final long errorCount;

    private final boolean saved;
}
