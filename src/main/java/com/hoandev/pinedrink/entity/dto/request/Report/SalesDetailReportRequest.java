package com.hoandev.pinedrink.entity.dto.request.Report;

import com.hoandev.pinedrink.entity.enums.ReportFileFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Bộ lọc và định dạng của bảng kê chi tiết bán hàng. */
@Getter
@Setter
@NoArgsConstructor
public class SalesDetailReportRequest {
    @NotBlank
    private String branchId;

    @NotNull
    private LocalDate fromDate;

    @NotNull
    private LocalDate toDate;

    private String productId;

    @NotNull
    private ReportFileFormat fileFormat;
}
