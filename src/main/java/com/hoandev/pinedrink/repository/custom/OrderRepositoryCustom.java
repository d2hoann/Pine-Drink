package com.hoandev.pinedrink.repository.custom;

import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;

import java.time.LocalDate;
import java.util.List;

/** Truy vấn báo cáo chuyên biệt của đơn hàng. */
public interface OrderRepositoryCustom {

    /**
     * Lấy một trang bảng kê bán hàng từ stored procedure.
     *
     * @param branchId chi nhánh cần lấy dữ liệu
     * @param fromDate ngày hoàn tất bắt đầu, được tính bao gồm
     * @param toDate ngày hoàn tất kết thúc, được tính bao gồm
     * @param productId sản phẩm cần lọc hoặc {@code null}
     * @param offset số dòng bỏ qua
     * @param limit số dòng tối đa trả về
     * @return các dòng báo cáo đã được ánh xạ kiểu
     */
    List<SalesDetailReportResult> findSalesDetailReport(
            String branchId,
            LocalDate fromDate,
            LocalDate toDate,
            String productId,
            int offset,
            int limit);
}
