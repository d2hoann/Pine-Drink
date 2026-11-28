package com.hoandev.pinedrink.entity.dto.response.Dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dữ liệu xu hướng doanh thu được trao đổi qua API. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueTrendResponse {
    private LocalDate date;
    private BigDecimal revenue;
    private long orders;
    private BigDecimal averageOrderValue;
}
