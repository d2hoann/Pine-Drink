package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.repository.result.ReconciliationTotal;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/** Đọc tổng theo kênh từ thủ tục đối soát. */
@Repository
@RequiredArgsConstructor
public class ReconciliationQueryRepository {
    private final EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<ReconciliationTotal> findTotals(String branchId, LocalDate date) {
        return entityManager.createNativeQuery(
                        "CALL sp_sales_reconciliation(:branchId, :startAt, :endAt)", "ReconciliationTotalMapping")
                .setParameter("branchId", branchId)
                .setParameter("startAt", date.atStartOfDay())
                .setParameter("endAt", date.plusDays(1).atStartOfDay())
                .getResultList();
    }
}
