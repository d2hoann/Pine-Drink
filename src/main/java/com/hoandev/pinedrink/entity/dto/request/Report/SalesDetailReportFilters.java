package com.hoandev.pinedrink.entity.dto.request.Report;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Bộ lọc được lưu cùng job xuất bảng kê bán hàng. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesDetailReportFilters {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String productId;
}
