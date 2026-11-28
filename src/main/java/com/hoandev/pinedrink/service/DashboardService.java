package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.response.Dashboard.DashboardDataResponse;

import java.time.LocalDate;

/** Định nghĩa các thao tác nghiệp vụ bảng điều khiển kinh doanh. */
public interface DashboardService {
    /**
     *  Lấy toàn bộ thông tin trên 1 request
     *
     *
     * @param fromDate ngày bắt đầu lọc
     * @param toDate ngày kết thúc lọc
     * @param branchId định danh chi nhánh
     * @param limit số kết quả tối đa cần lấy
     * @return số liệu tổng quan, xu hướng và các nhóm kết quả theo bộ lọc
     */
    DashboardDataResponse getAllData(LocalDate fromDate, LocalDate toDate, String branchId, Integer limit);
}
