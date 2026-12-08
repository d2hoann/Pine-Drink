package com.hoandev.pinedrink.entity.dto.request.Attendance;

import com.hoandev.pinedrink.entity.enums.PayrollPaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RecordPayrollPaymentRequest(
        @NotNull UUID batchId,
        @NotNull LocalDate paidOn,
        @NotNull PayrollPaymentMethod method,
        @Size(max = 255) String note,
        @NotEmpty List<@NotNull @Valid Line> lines
) {
    public record Line(
            @NotBlank @Size(max = 36) String lineId,
            @NotNull @Positive @Digits(integer = 18, fraction = 0) BigDecimal amount
    ) {}
}
