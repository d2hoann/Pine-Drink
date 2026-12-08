package com.hoandev.pinedrink.entity.dto.request.Report;

import com.hoandev.pinedrink.entity.enums.ReconciliationChannel;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Map;

/** Số kiểm đếm và số thực nhận để gửi duyệt phiếu. */
public record SubmitClosingRequest(
        @NotBlank @Size(max = 64) String basisToken,
        @PositiveOrZero Long version,
        @NotNull @DecimalMin("0") @Digits(integer = 16, fraction = 2) BigDecimal openingCash,
        @NotNull Map<ReconciliationChannel, @NotNull @DecimalMin("0") @Digits(integer = 16, fraction = 2) BigDecimal> actualAmounts,
        @Size(max = 500) String note) {
}
