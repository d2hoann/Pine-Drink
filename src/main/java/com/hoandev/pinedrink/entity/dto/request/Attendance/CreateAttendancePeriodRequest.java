package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Dữ liệu yêu cầu tạo kỳ chấm công. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAttendancePeriodRequest {
    @NotBlank
    @Size(max = 36)
    private String branchId;

    @NotBlank
    private String month;
}
