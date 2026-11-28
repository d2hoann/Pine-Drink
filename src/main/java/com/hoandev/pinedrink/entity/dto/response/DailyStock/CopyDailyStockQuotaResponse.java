package com.hoandev.pinedrink.entity.dto.response.DailyStock;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** Dữ liệu Copy hạn mức bán trong ngày được trao đổi qua API. */
@Data
@Builder
public class CopyDailyStockQuotaResponse {
    private String branchId;
    private LocalDate sourceDate;
    private LocalDate targetDate;
    private boolean overwrite;
    private int createdCount;
    private int updatedCount;
    private int skippedCount;
}
