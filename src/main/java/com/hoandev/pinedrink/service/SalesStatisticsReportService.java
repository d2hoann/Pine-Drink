package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.report.BestSellerReportDto;
import com.hoandev.pinedrink.entity.dto.report.GeneratedReportFile;
import com.hoandev.pinedrink.entity.dto.report.RevenueReportDto;
import com.hoandev.pinedrink.entity.dto.request.Report.BestSellerReportRequest;
import com.hoandev.pinedrink.entity.dto.request.Report.RevenueReportRequest;

/** Báo cáo tổng hợp bán hàng trong phạm vi chi nhánh của tài khoản hiện tại. */
public interface SalesStatisticsReportService {

    /**
     * Tổng hợp doanh thu theo chi nhánh.
     *
     * @param request bộ lọc báo cáo
     * @return các dòng doanh thu và dòng tổng
     */
    RevenueReportDto revenue(RevenueReportRequest request);

    /**
     * Xuất báo cáo doanh thu theo chi nhánh.
     *
     * @param request bộ lọc và định dạng tệp
     * @return tệp báo cáo
     */
    GeneratedReportFile exportRevenue(RevenueReportRequest request);

    /**
     * Xếp hạng sản phẩm bán chạy.
     *
     * @param request bộ lọc báo cáo
     * @return các sản phẩm theo thứ hạng
     */
    BestSellerReportDto bestSellers(BestSellerReportRequest request);

    /**
     * Xuất báo cáo sản phẩm bán chạy.
     *
     * @param request bộ lọc và định dạng tệp
     * @return tệp báo cáo
     */
    GeneratedReportFile exportBestSellers(BestSellerReportRequest request);
}
