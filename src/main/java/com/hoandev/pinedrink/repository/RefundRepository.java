package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Truy cập và lưu yêu cầu hoàn tiền. */
@Repository
public interface RefundRepository extends JpaRepository<Refund, String> {

    /**
     * Kiểm tra giao dịch đã có yêu cầu hoàn tiền hay chưa.
     *
     * @param transactionId định danh giao dịch thanh toán
     * @return {@code true} nếu đã có yêu cầu hoàn tiền
     */
    boolean existsByTransactionId(String transactionId);
}
