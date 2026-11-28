package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.OrderItemTopping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu topping của mặt hàng trong đơn. */
@Repository
public interface OrderItemToppingRepository extends JpaRepository<OrderItemTopping, String> {

    /**
     * Tìm topping của mặt hàng trong đơn theo định danh mặt hàng trong đơn nằm trong danh sách.
     *
     * @param orderItemIds danh sách định danh mặt hàng trong đơn
     * @return danh sách topping của mặt hàng trong đơn thỏa các điều kiện yêu cầu
     */
    @Query("SELECT t FROM OrderItemTopping t WHERE t.orderItem.id IN :orderItemIds")
    List<OrderItemTopping> findByOrderItemIdIn(@Param("orderItemIds") List<String> orderItemIds);
}
