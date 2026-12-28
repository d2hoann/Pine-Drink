package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.VoucherUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu lượt sử dụng mã ưu đãi. */
@Repository
public interface VoucherUsageRepository extends JpaRepository<VoucherUsage, String> {
    /**
     * Counts the number of usage records for a given voucher and customer.
     *
     * @param voucherId the ID of the voucher
     * @param customerId the ID of the customer
     * @return the number of usage records
     */
    long countByVoucherIdAndCustomerIdAndStatus(String voucherId, String customerId, String status);

    /**
     * Tìm lượt dùng voucher của đơn theo trạng thái.
     *
     * @param orderId định danh đơn hàng
     * @param status trạng thái lượt dùng
     * @return các lượt dùng phù hợp
     */
    List<VoucherUsage> findByOrderIdAndStatus(String orderId, String status);
}
