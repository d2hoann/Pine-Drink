package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.PaymentIntent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu yêu cầu thanh toán. */
@Repository
public interface PaymentIntentRepository extends JpaRepository<PaymentIntent, String> {

    /**
     * Tìm yêu cầu thanh toán theo đơn hàng, nhà cung cấp.
     *
     * @param orderId định danh đơn hàng
     * @param provider nhà cung cấp
     * @return yêu cầu thanh toán tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            select intent
            from PaymentIntent intent
            where intent.order.id = :orderId
              and intent.provider = :provider
            """)
    Optional<PaymentIntent> findByOrderAndProvider(
            @Param("orderId") String orderId,
            @Param("provider") String provider
    );
}
