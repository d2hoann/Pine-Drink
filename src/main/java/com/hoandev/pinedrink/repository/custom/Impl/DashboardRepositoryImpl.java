package com.hoandev.pinedrink.repository.custom.Impl;

import com.hoandev.pinedrink.entity.dto.response.Dashboard.BranchPerformanceResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.DashboardOverviewResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.OrderStatusSummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.RevenueTrendResponse;
import com.hoandev.pinedrink.entity.dto.response.Dashboard.TopProductResponse;
import com.hoandev.pinedrink.repository.DashboardRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/** Truy vấn mở rộng cho bảng điều khiển kinh doanh. */
@Repository
public class DashboardRepositoryImpl implements DashboardRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /** {@inheritDoc} */
    @Override
    public DashboardOverviewResponse getOverview(LocalDate fromDate, LocalDate toDate, String branchId) {
        Query query = entityManager.createNativeQuery("CALL sp_dashboard_overview(:startAt, :endAt, :branchId)");
        setDateRangeAndBranch(query, fromDate, toDate, branchId);
        Object[] row = singleRow(query.getResultList());
        return DashboardOverviewResponse.builder()
                .totalRevenue(toBigDecimal(row[0]))
                .completedOrders(toLong(row[1]))
                .cancelledOrders(toLong(row[2]))
                .averageOrderValue(toBigDecimal(row[3]))
                .newCustomers(toLong(row[4]))
                .build();
    }

    /** {@inheritDoc} */
    @Override
    public List<RevenueTrendResponse> getRevenueTrend(LocalDate fromDate, LocalDate toDate, String branchId) {
        Query query = entityManager.createNativeQuery("CALL sp_dashboard_revenue_trend(:fromDate, :startAt, :endAt, :branchId)");
        setDateRangeAndBranch(query, fromDate, toDate, branchId);
        query.setParameter("fromDate", fromDate);
        return rows(query).stream()
                .map(row -> RevenueTrendResponse.builder()
                        .date(toLocalDate(row[0]))
                        .revenue(toBigDecimal(row[1]))
                        .orders(toLong(row[2]))
                        .averageOrderValue(toBigDecimal(row[3]))
                        .build())
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<OrderStatusSummaryResponse> getOrderStatus(LocalDate fromDate, LocalDate toDate, String branchId) {
        Query query = entityManager.createNativeQuery("CALL sp_dashboard_order_status(:startAt, :endAt, :branchId)");
        setDateRangeAndBranch(query, fromDate, toDate, branchId);
        return rows(query).stream()
                .map(row -> OrderStatusSummaryResponse.builder()
                        .status((String) row[0])
                        .count(toLong(row[1]))
                        .build())
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<TopProductResponse> getTopProducts(LocalDate fromDate, LocalDate toDate, String branchId, int limit) {
        Query query = entityManager.createNativeQuery("CALL sp_dashboard_top_products(:startAt, :endAt, :branchId, :limit)");
        setDateRangeAndBranch(query, fromDate, toDate, branchId);
        query.setParameter("limit", limit);
        return rows(query).stream()
                .map(row -> TopProductResponse.builder()
                        .productId((String) row[0])
                        .productName((String) row[1])
                        .quantitySold(toLong(row[2]))
                        .revenue(toBigDecimal(row[3]))
                        .build())
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<BranchPerformanceResponse> getBranchPerformance(LocalDate fromDate, LocalDate toDate) {
        Query query = entityManager.createNativeQuery("CALL sp_dashboard_branch_performance(:startAt, :endAt)");
        setDateRange(query, fromDate, toDate);
        return rows(query).stream()
                .map(row -> BranchPerformanceResponse.builder()
                        .branchId((String) row[0])
                        .branchName((String) row[1])
                        .revenue(toBigDecimal(row[2]))
                        .completedOrders(toLong(row[3]))
                        .cancelledOrders(toLong(row[4]))
                        .averageOrderValue(toBigDecimal(row[5]))
                        .build())
                .toList();
    }

    /**
     * Thiết lập ngày Range And chi nhánh.
     *
     * @param query nội dung tìm kiếm hoặc đối tượng truy vấn
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @param branchId định danh chi nhánh
     */
    private void setDateRangeAndBranch(Query query, LocalDate fromDate, LocalDate toDate, String branchId) {
        setDateRange(query, fromDate, toDate);
        query.setParameter("branchId", branchId);
    }

    /**
     * Lấy các dòng kết quả của truy vấn số liệu.
     *
     * @param query nội dung tìm kiếm hoặc đối tượng truy vấn
     * @return danh sách bảng điều khiển kinh doanh thỏa các điều kiện yêu cầu
     */
    @SuppressWarnings("unchecked")
    private List<Object[]> rows(Query query) {
        return query.getResultList();
    }

    /**
     * Lấy một dòng chỉ số tổng hợp từ truy vấn.
     *
     * @param resultList danh sách kết quả truy vấn
     * @return một dòng chỉ số tổng hợp từ truy vấn
     */
    private Object[] singleRow(List<?> resultList) {
        return resultList.isEmpty() ? new Object[]{BigDecimal.ZERO, 0, 0, BigDecimal.ZERO, 0} : (Object[]) resultList.get(0);
    }

    /**
     * Chuyển giá trị sang kiểu BigDecimal.
     *
     * @param value giá trị
     * @return giá trị sang kiểu BigDecimal
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(value.toString());
    }

    /**
     * Chuyển giá trị sang kiểu Long.
     *
     * @param value giá trị
     * @return giá trị sang kiểu Long
     */
    private long toLong(Object value) {
        return value instanceof Number number ? number.longValue() : Long.parseLong(value.toString());
    }

    /**
     * Chuyển giá trị sang kiểu LocalDate.
     *
     * @param value giá trị
     * @return giá trị sang kiểu LocalDate
     */
    private LocalDate toLocalDate(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    /** Truyền mốc 0 giờ theo giờ cửa hàng, driver quy đổi sang múi giờ lưu trong cơ sở dữ liệu. */
    private void setDateRange(Query query, LocalDate fromDate, LocalDate toDate) {
        query.setParameter("startAt", fromDate.atStartOfDay());
        query.setParameter("endAt", toDate.plusDays(1).atStartOfDay());
    }
}
