package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.entity.Order;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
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
                "CALL sp_report_sales_detail(:branchId, :startAt, :endAt, :productId, :offset, :limit)",
                "SalesDetailReportResultMapping");
        query.setParameter("branchId", branchId);
        query.setParameter("startAt", fromDate.atStartOfDay());
        query.setParameter("endAt", toDate.plusDays(1).atStartOfDay());
        query.setParameter("productId", productId);
        query.setParameter("offset", offset);
        query.setParameter("limit", limit);
        return query.getResultList();
    }

    /** {@inheritDoc} */
    @Override
    public Page<Order> searchOrders(
            Collection<String> branchIds, String status, String keyword, LocalDate orderDate, Pageable pageable) {
        if (branchIds != null && branchIds.isEmpty()) {
            return Page.empty(pageable);
        }
        Map<String, Object> parameters = new LinkedHashMap<>();
        String where = searchCondition(branchIds, keyword, orderDate, parameters);
        if (StringUtils.hasText(status)) {
            where += " AND o.status = :status";
            parameters.put("status", status);
        }
        TypedQuery<Order> dataQuery = entityManager.createQuery(
                "SELECT o FROM Order o JOIN FETCH o.branch b" + where + " ORDER BY o.createdAt DESC, o.id DESC", Order.class);
        TypedQuery<Long> countQuery = entityManager.createQuery("SELECT count(o) FROM Order o JOIN o.branch b" + where, Long.class);
        parameters.forEach(dataQuery::setParameter);
        parameters.forEach(countQuery::setParameter);
        if (pageable.isPaged()) {
            dataQuery.setFirstResult(Math.toIntExact(pageable.getOffset())).setMaxResults(pageable.getPageSize());
        }
        return PageableExecutionUtils.getPage(dataQuery.getResultList(), pageable, countQuery::getSingleResult);
    }

    /** {@inheritDoc} */
    @Override
    public Map<String, Long> countOrdersByStatus(Collection<String> branchIds, String keyword, LocalDate orderDate) {
        if (branchIds != null && branchIds.isEmpty()) {
            return Map.of();
        }
        Map<String, Object> parameters = new LinkedHashMap<>();
        TypedQuery<Object[]> query = entityManager.createQuery("SELECT o.status, count(o) FROM Order o JOIN o.branch b"
                + searchCondition(branchIds, keyword, orderDate, parameters) + " GROUP BY o.status", Object[].class);
        parameters.forEach(query::setParameter);
        return query.getResultList().stream().collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
    }

    private static String searchCondition(
            Collection<String> branchIds, String keyword, LocalDate orderDate, Map<String, Object> parameters) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (branchIds != null) {
            where.append(" AND b.id IN :branchIds");
            parameters.put("branchIds", branchIds);
        }
        if (orderDate != null) {
            where.append(" AND o.createdAt >= :startAt AND o.createdAt < :endAt");
            parameters.put("startAt", orderDate.atStartOfDay());
            parameters.put("endAt", orderDate.plusDays(1).atStartOfDay());
        }
        if (StringUtils.hasText(keyword)) {
            // Collation của MySQL bỏ qua dấu tiếng Việt, riêng chữ đ phải đổi tay.
            String normalized = keyword.strip().toLowerCase(Locale.ROOT).replace('đ', 'd')
                    .replace("!", "!!").replace("%", "!%").replace("_", "!_");
            where.append(" AND replace(lower(concat(o.orderCode, ' ', o.customerName, ' ', o.customerPhone, ' ', b.name)),")
                    .append(" 'đ', 'd') LIKE :keyword ESCAPE '!'");
            parameters.put("keyword", "%" + normalized + "%");
        }
        return where.toString();
    }
}
