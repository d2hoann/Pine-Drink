package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.PayrollStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Dữ liệu bảng lương được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class PayrollResponse {
    private final String id;

    private final String periodId;

    private final PayrollStatus status;

    private final LocalDateTime confirmedAt;

    private final String confirmedBy;

    private final List<PayrollLineResponse> lines;

    private final BigDecimal total;
}
