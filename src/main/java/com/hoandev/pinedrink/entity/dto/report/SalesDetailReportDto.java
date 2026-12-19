package com.hoandev.pinedrink.entity.dto.report;

import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

/** Dữ liệu hoàn chỉnh được truyền vào mẫu Jasper bảng kê bán hàng. */
@Getter
@Builder
public class SalesDetailReportDto {
    private String title;
    private String branchName;
    private String dateRange;
    private String generatedAt;
    private long totalRows;
    private BigDecimal reportTotal;
    private List<SalesDetailReportResult> items;
}
