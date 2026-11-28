package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.OrderDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu thông tin giao hàng của đơn. */
@Repository
public interface OrderDeliveryRepository extends JpaRepository<OrderDelivery, String> {
    /**
     * Tìm thông tin giao hàng của đơn theo định danh đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @return thông tin giao hàng của đơn tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<OrderDelivery> findByOrderId(String orderId);
}
