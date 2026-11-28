package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu lịch sử trạng thái đơn hàng. */
@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, String> {
    /**
     * Tìm lịch sử trạng thái đơn hàng theo định danh đơn hàng và sắp xếp theo định danh bản ghi.
     *
     * @param orderId định danh đơn hàng
     * @return danh sách lịch sử trạng thái đơn hàng thỏa các điều kiện yêu cầu
     */
    List<OrderStatusHistory> findByOrderIdOrderByIdAsc(String orderId);
}
