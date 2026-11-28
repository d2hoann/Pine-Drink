package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Dữ liệu yêu cầu lưu nhân viên chấm công. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAttendanceEmployeeRequest {
    @NotBlank
    @Size(max = 36)
    private String branchId;

    @NotBlank
    @Size(max = 36)
    private String accountId;

    @NotBlank
    @Size(max = 50)
    private String externalCode;
}
