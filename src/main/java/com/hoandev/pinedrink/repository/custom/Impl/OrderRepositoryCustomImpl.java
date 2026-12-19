package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.repository.custom.OrderRepositoryCustom;
import com.hoandev.pinedrink.repository.result.SalesDetailReportResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Gọi stored procedure và ánh xạ kết quả bảng kê bán hàng sang kiểu rõ ràng. */
@Repository
public class OrderRepositoryCustomImpl implements OrderRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @SuppressWarnings("unchecked")
    @Transactional(readOnly = true)
    public List<SalesDetailReportResult> findSalesDetailReport(
            String branchId,
            LocalDate fromDate,
            LocalDate toDate,
            String productId,
            int offset,
            int limit) {
        Query query = entityManager.createNativeQuery(
                "CALL sp_report_sales_detail(:branchId, :fromDate, :toDate, :productId, :offset, :limit)",
                "SalesDetailReportResultMapping");
        query.setParameter("branchId", branchId);
        query.setParameter("fromDate", fromDate);
        query.setParameter("toDate", toDate);
        query.setParameter("productId", productId);
        query.setParameter("offset", offset);
        query.setParameter("limit", limit);
        return query.getResultList();
    }
}
