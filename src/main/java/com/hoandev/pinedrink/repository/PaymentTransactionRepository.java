package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.PaymentTransaction;
import com.hoandev.pinedrink.repository.result.ReconciliationPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu giao dịch thanh toán. */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, String> {
    @Query("""
            select new com.hoandev.pinedrink.repository.result.ReconciliationPayment(
                p.id, p.transactionCode, p.order.orderCode, p.paymentMethod, p.amount, p.paidAt)
            from PaymentTransaction p
            where p.order.branch.id = :branchId and p.status = 'PAID' and p.currency = 'VND'
              and p.paidAt >= :start and p.paidAt < :end
            order by p.paidAt desc, p.id
            """)
    Page<ReconciliationPayment> findReconciliationPayments(
            String branchId, LocalDateTime start, LocalDateTime end, Pageable pageable);


    /**
     * Tìm giao dịch thanh toán mới nhất theo đơn hàng, Method, trạng thái.
     *
     * @param orderId định danh đơn hàng
     * @param paymentMethod phương thức thanh toán
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return giao dịch thanh toán tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            select transaction
            from PaymentTransaction transaction
            where transaction.order.id = :orderId
              and transaction.paymentMethod = :paymentMethod
              and transaction.status = :status
            order by transaction.createdAt desc
            limit 1
            """)
    Optional<PaymentTransaction> findLatestByOrderAndMethodAndStatus(
            @Param("orderId") String orderId,
            @Param("paymentMethod") String paymentMethod,
            @Param("status") String status
    );

    /**
     * Tìm giao dịch thanh toán theo mã giao dịch, phương thức thanh toán.
     *
     * @param transactionCode mã giao dịch
     * @param paymentMethod phương thức thanh toán
     * @return giao dịch thanh toán tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<PaymentTransaction> findByTransactionCodeAndPaymentMethod(
            String transactionCode,
            String paymentMethod
    );

    /**
     * Tìm giao dịch thanh toán mới nhất theo đơn hàng.
     *
     * @param orderId định danh đơn hàng
     * @return giao dịch thanh toán tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            select transaction
            from PaymentTransaction transaction
            where transaction.order.id = :orderId
            order by transaction.createdAt desc
            limit 1
            """)
    Optional<PaymentTransaction> findLatestByOrder(@Param("orderId") String orderId);

    /**
     * Tìm giao dịch thanh toán gần nhất của đơn theo trạng thái.
     *
     * @param orderId định danh đơn hàng
     * @param status trạng thái giao dịch
     * @return giao dịch tìm được, hoặc rỗng nếu không có
     */
    Optional<PaymentTransaction> findFirstByOrderIdAndStatusOrderByPaidAtDesc(String orderId, String status);
}
