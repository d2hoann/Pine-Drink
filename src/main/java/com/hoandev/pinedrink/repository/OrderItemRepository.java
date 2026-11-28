package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu mặt hàng trong đơn. */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    /**
     * Tìm mặt hàng trong đơn theo định danh đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @return danh sách mặt hàng trong đơn thỏa các điều kiện yêu cầu
     */
    List<OrderItem> findByOrderId(String orderId);

    /**
     * Tìm mặt hàng trong đơn theo đơn hàng định danh bản ghi With biến thể.
     *
     * @param orderId định danh đơn hàng
     * @return danh sách mặt hàng trong đơn thỏa các điều kiện yêu cầu
     */
    @Query("SELECT i FROM OrderItem i LEFT JOIN FETCH i.variant WHERE i.order.id = :orderId")
    List<OrderItem> findByOrderIdWithVariant(@Param("orderId") String orderId);
    
    /**
     * Tìm mặt hàng trong đơn theo định danh đơn hàng nằm trong danh sách.
     *
     * @param orderIds danh sách định danh đơn hàng
     * @return danh sách mặt hàng trong đơn thỏa các điều kiện yêu cầu
     */
    @Query("SELECT i FROM OrderItem i WHERE i.order.id IN :orderIds")
    List<OrderItem> findByOrderIdIn(@Param("orderIds") List<String> orderIds);
}
