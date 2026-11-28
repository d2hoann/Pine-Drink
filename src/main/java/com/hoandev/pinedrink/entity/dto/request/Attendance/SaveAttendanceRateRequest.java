package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Dữ liệu yêu cầu lưu đơn giá lương theo giờ. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAttendanceRateRequest {
    @NotBlank
    @Size(max = 36)
    private String branchId;

    @NotBlank
    @Size(max = 36)
    private String employeeId;

    @NotBlank
    private String month;

    @NotNull
    @Positive
    @Digits(integer = 12, fraction = 0)
    private BigDecimal hourlyRate;
}
