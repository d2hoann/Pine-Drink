package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Cart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu giỏ hàng. */
@Repository
public interface CartRepository extends JpaRepository<Cart, String> {
    /**
     * Tìm giỏ hàng theo định danh khách hàng, định danh chi nhánh, trạng thái.
     *
     * @param customerId định danh khách hàng
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return giỏ hàng tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<Cart> findByCustomerIdAndBranchIdAndStatus(String customerId, String branchId, String status);
    
    /**
     * Tìm giỏ hàng theo định danh khách hàng, định danh chi nhánh, trạng thái với khóa cập nhật trong giao
     * dịch.
     *
     * @param customerId định danh khách hàng
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return giỏ hàng tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cart c WHERE c.customer.id = :customerId AND c.branch.id = :branchId AND c.status = :status")
    Optional<Cart> findByCustomerIdAndBranchIdAndStatusForUpdate(
            @Param("customerId") String customerId,
            @Param("branchId") String branchId,
            @Param("status") String status);
}
