package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Dữ liệu yêu cầu cập nhật phụ cấp trên dòng lương. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePayrollAllowanceRequest {
    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 0)
    private BigDecimal amount;
}
