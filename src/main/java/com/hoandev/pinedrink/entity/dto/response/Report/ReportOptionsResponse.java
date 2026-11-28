package com.hoandev.pinedrink.entity.dto.response.Report;

import com.hoandev.pinedrink.entity.dto.response.Category.CategoryOptionResponse;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Dữ liệu tùy chọn dùng để lọc báo cáo được trao đổi qua API. */
@Data
@Builder
public class ReportOptionsResponse {
    private List<CategoryOptionResponse> categories;
    private ReportJobStatsResponse stats;
}
