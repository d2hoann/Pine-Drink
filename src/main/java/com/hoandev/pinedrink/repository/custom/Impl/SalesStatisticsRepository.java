package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.entity.enums.BestSellerSort;
import com.hoandev.pinedrink.entity.enums.RevenueGrouping;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/** Truy vấn tổng hợp trên các đơn đã hoàn tất, cùng cách tính ngày với dashboard. */
@Repository
@RequiredArgsConstructor
public class SalesStatisticsRepository {

    private final EntityManager entityManager;

    /**
     * Gộp doanh thu theo chi nhánh và thời gian.
     *
     * @param branchIds các chi nhánh được xem, null nghĩa là tất cả
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param grouping cách gộp theo thời gian
     * @return ngày đầu kỳ, mã và tên chi nhánh, số đơn, tiền hàng, giảm giá, phí giao, thực thu
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> findRevenue(
            Collection<String> branchIds, LocalDate fromDate, LocalDate toDate, RevenueGrouping grouping) {
        String period = grouping == RevenueGrouping.MONTH ? "DATE_SUB(t.day, INTERVAL DAYOFMONTH(t.day) - 1 DAY)" : "t.day";
        // startAt là 0 giờ của fromDate sau khi driver đổi múi giờ, nên độ lệch giữa hai giá trị cho biết ngày của cửa hàng.
        Query query = entityManager.createNativeQuery("""
                SELECT %s AS period, b.code, b.name, COUNT(*), SUM(t.subtotal_amount), SUM(t.discount_amount),
                       SUM(t.delivery_fee), SUM(t.total_amount)
                FROM (
                    SELECT o.branch_id, o.subtotal_amount, o.discount_amount, o.delivery_fee, o.total_amount,
                           DATE(DATE_ADD(o.completed_at, INTERVAL TIMESTAMPDIFF(SECOND, :startAt, :fromDate) SECOND)) AS day
                    FROM od_order o
                    WHERE %s
                ) t
                JOIN ce_branch b ON b.id = t.branch_id
                GROUP BY period, b.id, b.code, b.name
                ORDER BY period, b.code
                """.formatted(period, completedOrders(branchIds)));
        query.setParameter("fromDate", fromDate);
        return bind(query, branchIds, fromDate, toDate).getResultList();
    }

    /**
     * Gộp số lượng và tiền hàng theo sản phẩm, xếp hạng giảm dần.
     *
     * @param branchIds các chi nhánh được xem, null nghĩa là tất cả
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param sort tiêu chí xếp hạng
     * @param limit số sản phẩm tối đa
     * @return mã, tên, danh mục, số đơn, số lượng, tiền hàng, tổng số lượng và tổng tiền hàng của mọi sản phẩm
     */
    @SuppressWarnings("unchecked")
    public List<Object[]> findBestSellers(
            Collection<String> branchIds, LocalDate fromDate, LocalDate toDate, BestSellerSort sort, int limit) {
        String order = sort == BestSellerSort.REVENUE ? "revenue DESC, quantity DESC" : "quantity DESC, revenue DESC";
        // Gộp theo mã lưu trong đơn để vẫn tính được sản phẩm đã bị xóa khỏi thực đơn.
        Query query = entityManager.createNativeQuery("""
                SELECT i.product_code, MAX(i.product_name), MAX(c.name), COUNT(DISTINCT o.id),
                       SUM(i.quantity) AS quantity, SUM(i.total_price) AS revenue,
                       SUM(SUM(i.quantity)) OVER (), SUM(SUM(i.total_price)) OVER ()
                FROM od_order o
                JOIN od_order_item i ON i.order_id = o.id
                LEFT JOIN pr_product p ON p.id = i.product_id
                LEFT JOIN pr_category c ON c.id = p.category_id
                WHERE %s
                GROUP BY i.product_code
                ORDER BY %s, i.product_code
                LIMIT :limit
                """.formatted(completedOrders(branchIds), order));
        query.setParameter("limit", limit);
        return bind(query, branchIds, fromDate, toDate).getResultList();
    }

    private static String completedOrders(Collection<String> branchIds) {
        return "o.status = 'COMPLETED' AND o.completed_at >= :startAt AND o.completed_at < :endAt"
                + (branchIds == null ? "" : " AND o.branch_id IN (:branchIds)");
    }

    private static Query bind(Query query, Collection<String> branchIds, LocalDate fromDate, LocalDate toDate) {
        query.setParameter("startAt", fromDate.atStartOfDay());
        query.setParameter("endAt", toDate.plusDays(1).atStartOfDay());
        if (branchIds != null) {
            query.setParameter("branchIds", branchIds);
        }
        return query;
    }
}
