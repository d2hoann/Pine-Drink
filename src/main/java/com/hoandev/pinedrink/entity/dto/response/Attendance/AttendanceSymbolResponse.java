package com.hoandev.pinedrink.entity.dto.response.Attendance;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/** Dữ liệu ký hiệu chấm công theo buổi được trao đổi qua API. */
@Getter
@AllArgsConstructor
public class AttendanceSymbolResponse {

    private final String code;
    private final String name;
    private final BigDecimal sessionUnits;
    private final int paidPercent;
    private final boolean worked;
    private final boolean active;
}
