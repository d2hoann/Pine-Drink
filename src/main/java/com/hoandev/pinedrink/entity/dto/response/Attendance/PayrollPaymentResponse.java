package com.hoandev.pinedrink.entity.dto.response.Attendance;

import com.hoandev.pinedrink.entity.enums.PayrollPaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PayrollPaymentResponse(
        String id,
        String lineId,
        BigDecimal amount,
        LocalDate paidOn,
        PayrollPaymentMethod method,
        String note,
        LocalDateTime recordedAt,
        String recordedBy
) {}
