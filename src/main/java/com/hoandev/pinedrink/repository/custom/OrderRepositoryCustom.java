package com.hoandev.pinedrink.repository.custom;

import com.hoandev.pinedrink.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Collection;
import java.util.Map;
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

    /**
     * Tìm đơn hàng, mới nhất trước.
     *
     * @param branchIds các chi nhánh được xem, null nghĩa là tất cả
     * @param status trạng thái cần lọc, có thể rỗng
     * @param keyword mã đơn, khách hàng, số điện thoại hoặc chi nhánh, có thể rỗng
     * @param orderDate ngày đặt, có thể rỗng
     * @param pageable thông tin phân trang
     * @return trang đơn hàng kèm chi nhánh
     */
    Page<Order> searchOrders(Collection<String> branchIds, String status, String keyword, LocalDate orderDate, Pageable pageable);

    /**
     * Đếm đơn theo trạng thái với cùng điều kiện tìm kiếm.
     *
     * @param branchIds các chi nhánh được xem, null nghĩa là tất cả
     * @param keyword từ khóa, có thể rỗng
     * @param orderDate ngày đặt, có thể rỗng
     * @return số đơn theo mã trạng thái
     */
    Map<String, Long> countOrdersByStatus(Collection<String> branchIds, String keyword, LocalDate orderDate);
}
