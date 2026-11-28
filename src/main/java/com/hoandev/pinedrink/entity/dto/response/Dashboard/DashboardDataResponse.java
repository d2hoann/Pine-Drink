package com.hoandev.pinedrink.entity.dto.response.Dashboard;

import com.hoandev.pinedrink.entity.dto.response.Branch.BranchResponse;
import lombok.*;

import java.util.List;

/** Dữ liệu dữ liệu tổng hợp trên bảng điều khiển được trao đổi qua API. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDataResponse {
    private DashboardOverviewResponse overview;
    private List<RevenueTrendResponse> revenueTrend;
    private List<OrderStatusSummaryResponse> orderStatus;
    private List<TopProductResponse> topProducts;
    private List<BranchPerformanceResponse> branchPerformance;
    private List<BranchResponse> availableBranches;
}
