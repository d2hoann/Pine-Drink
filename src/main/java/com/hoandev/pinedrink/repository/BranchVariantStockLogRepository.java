package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.BranchVariantStockLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu nhật ký thay đổi hạn mức của biến thể. */
@Repository
public interface BranchVariantStockLogRepository extends JpaRepository<BranchVariantStockLog, String> {
    /**
     * Tìm nhật ký thay đổi hạn mức của biến thể theo mã hạn mức bán trong ngày.
     *
     * @param dailyStockId mã hạn mức bán trong ngày
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu nhật ký thay đổi hạn mức của biến thể cùng thông tin phân trang
     */
    Page<BranchVariantStockLog> findByDailyStockId(String dailyStockId, Pageable pageable);
    /**
     * Tìm nhật ký thay đổi hạn mức của biến thể theo định danh đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu nhật ký thay đổi hạn mức của biến thể cùng thông tin phân trang
     */
    Page<BranchVariantStockLog> findByOrderId(String orderId, Pageable pageable);
}
