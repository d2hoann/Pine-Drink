package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Dữ liệu yêu cầu lưu ký hiệu chấm công theo buổi. */
@Getter
@Setter
public class SaveAttendanceSymbolRequest {

    @NotBlank
    @Size(max = 36)
    private String branchId;

    @NotBlank
    @Size(max = 20)
    private String code;

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotNull
    private BigDecimal sessionUnits;

    @Min(0)
    @Max(100)
    private int paidPercent;

    private boolean worked;

    private boolean active;
}
