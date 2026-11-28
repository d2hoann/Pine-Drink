package com.hoandev.pinedrink.entity.dto.response.Report;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/** Dữ liệu tác vụ xuất báo cáo được trao đổi qua API. */
@Getter
@Builder
public class ReportJobResponse {
    private String id;
    private String reportType;
    private String fileFormat;
    private String branchId;
    private String filters;
    private String status;
    private String fileUrl;
    private String errorMessage;
    private LocalDateTime requestedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
