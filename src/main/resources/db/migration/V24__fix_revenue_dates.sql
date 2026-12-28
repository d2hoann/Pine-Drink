-- Doanh thu theo ngày của cửa hàng.
--
-- Cột thời gian lưu theo UTC, nên các procedure nhận sẵn mốc bắt đầu và kết thúc do ứng dụng quy đổi:
--   p_start_at được tính bao gồm, p_end_at không bao gồm.
-- Doanh thu tính theo ngày hoàn tất đơn, giống bảng kê chi tiết bán hàng.
-- p_branch_id = NULL nghĩa là xem toàn hệ thống.

DROP PROCEDURE IF EXISTS sp_dashboard_overview;
DROP PROCEDURE IF EXISTS sp_dashboard_revenue_trend;
DROP PROCEDURE IF EXISTS sp_dashboard_order_status;
DROP PROCEDURE IF EXISTS sp_dashboard_top_products;
DROP PROCEDURE IF EXISTS sp_dashboard_branch_performance;
DROP PROCEDURE IF EXISTS sp_report_sales_detail;

CREATE PROCEDURE sp_dashboard_overview(
    IN p_start_at DATETIME, IN p_end_at DATETIME, IN p_branch_id CHAR(36)
)
BEGIN
    SELECT
        COALESCE(SUM(o.total_amount), 0) AS totalRevenue,
        COUNT(*) AS completedOrders,
        (
            SELECT COUNT(*)
            FROM od_order c
            WHERE c.status = 'CANCELLED'
                AND c.created_at >= p_start_at AND c.created_at < p_end_at
                AND (p_branch_id IS NULL OR c.branch_id = p_branch_id)
        ) AS cancelledOrders,
        COALESCE(AVG(o.total_amount), 0) AS averageOrderValue,
        (
            SELECT COUNT(*)
            FROM (
                SELECT f.customer_id
                FROM od_order f
                WHERE f.customer_id IS NOT NULL
                    AND (p_branch_id IS NULL OR f.branch_id = p_branch_id)
                GROUP BY f.customer_id
                HAVING MIN(f.created_at) >= p_start_at AND MIN(f.created_at) < p_end_at
            ) first_orders
        ) AS newCustomers
    FROM od_order o
    WHERE o.status = 'COMPLETED'
        AND o.completed_at >= p_start_at AND o.completed_at < p_end_at
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id);
END;

CREATE PROCEDURE sp_dashboard_revenue_trend(
    IN p_from_date DATE, IN p_start_at DATETIME, IN p_end_at DATETIME, IN p_branch_id CHAR(36)
)
BEGIN
    -- p_start_at là 0 giờ của p_from_date, độ lệch giữa hai giá trị cho biết múi giờ cần cộng lại.
    DECLARE v_offset INT DEFAULT TIMESTAMPDIFF(SECOND, p_start_at, p_from_date);

    SELECT
        DATE(DATE_ADD(o.completed_at, INTERVAL v_offset SECOND)) AS revenueDate,
        SUM(o.total_amount) AS revenue,
        COUNT(*) AS orders,
        AVG(o.total_amount) AS averageOrderValue
    FROM od_order o
    WHERE o.status = 'COMPLETED'
        AND o.completed_at >= p_start_at AND o.completed_at < p_end_at
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY revenueDate
    ORDER BY revenueDate ASC;
END;

CREATE PROCEDURE sp_dashboard_order_status(
    IN p_start_at DATETIME, IN p_end_at DATETIME, IN p_branch_id CHAR(36)
)
BEGIN
    -- Phân bố trạng thái của các đơn được đặt trong khoảng.
    SELECT o.status AS orderStatus, COUNT(*) AS orderCount
    FROM od_order o
    WHERE o.created_at >= p_start_at AND o.created_at < p_end_at
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY o.status
    ORDER BY FIELD(o.status, 'PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'DELIVERING', 'COMPLETED', 'CANCELLED', 'REJECTED');
END;

CREATE PROCEDURE sp_dashboard_top_products(
    IN p_start_at DATETIME, IN p_end_at DATETIME, IN p_branch_id CHAR(36), IN p_limit INT
)
BEGIN
    SELECT
        oi.product_id AS productId,
        oi.product_name AS productName,
        SUM(oi.quantity) AS quantitySold,
        SUM(oi.total_price) AS revenue
    FROM od_order_item oi
    JOIN od_order o ON o.id = oi.order_id
    WHERE o.status = 'COMPLETED'
        AND o.completed_at >= p_start_at AND o.completed_at < p_end_at
        AND (p_branch_id IS NULL OR o.branch_id = p_branch_id)
    GROUP BY oi.product_id, oi.product_name
    ORDER BY quantitySold DESC, revenue DESC
    LIMIT p_limit;
END;

CREATE PROCEDURE sp_dashboard_branch_performance(IN p_start_at DATETIME, IN p_end_at DATETIME)
BEGIN
    -- LEFT JOIN giữ cả chi nhánh chưa có đơn.
    SELECT
        b.id AS branchId,
        b.name AS branchName,
        COALESCE(done.revenue, 0) AS revenue,
        COALESCE(done.orders, 0) AS completedOrders,
        COALESCE(cancelled.orders, 0) AS cancelledOrders,
        COALESCE(done.revenue / done.orders, 0) AS averageOrderValue
    FROM ce_branch b
    LEFT JOIN (
        SELECT branch_id, SUM(total_amount) AS revenue, COUNT(*) AS orders
        FROM od_order
        WHERE status = 'COMPLETED' AND completed_at >= p_start_at AND completed_at < p_end_at
        GROUP BY branch_id
    ) done ON done.branch_id = b.id
    LEFT JOIN (
        SELECT branch_id, COUNT(*) AS orders
        FROM od_order
        WHERE status = 'CANCELLED' AND created_at >= p_start_at AND created_at < p_end_at
        GROUP BY branch_id
    ) cancelled ON cancelled.branch_id = b.id
    ORDER BY revenue DESC, completedOrders DESC, b.name ASC;
END;

CREATE PROCEDURE sp_report_sales_detail(
    IN p_branch_id CHAR(36), IN p_start_at DATETIME, IN p_end_at DATETIME,
    IN p_product_id CHAR(36), IN p_offset INT, IN p_limit INT
)
BEGIN
    -- Giảm giá, phí giao và thực thu thuộc về cả đơn nên chỉ có khi không lọc theo sản phẩm.
    SELECT
        o.order_code AS orderCode,
        o.completed_at AS completedAt,
        b.code AS branchCode,
        b.name AS branchName,
        oi.product_code AS productCode,
        oi.product_name AS productName,
        oi.variant_name AS variantName,
        oi.quantity AS quantity,
        oi.unit_price AS unitPrice,
        oi.total_price AS lineTotal,
        o.order_type AS orderType,
        o.payment_method AS paymentMethod,
        o.customer_name AS customerName,
        COUNT(*) OVER() AS totalRows,
        COALESCE(SUM(oi.total_price) OVER(), 0) AS reportTotal,
        IF(p_product_id IS NULL, totals.discount, NULL) AS discountTotal,
        IF(p_product_id IS NULL, totals.delivery, NULL) AS deliveryTotal,
        IF(p_product_id IS NULL, totals.net, NULL) AS netTotal
    FROM od_order o
    JOIN od_order_item oi ON oi.order_id = o.id
    JOIN ce_branch b ON b.id = o.branch_id
    CROSS JOIN (
        SELECT SUM(discount_amount) AS discount, SUM(delivery_fee) AS delivery, SUM(total_amount) AS net
        FROM od_order
        WHERE status = 'COMPLETED' AND branch_id = p_branch_id
            AND completed_at >= p_start_at AND completed_at < p_end_at
    ) totals
    WHERE o.status = 'COMPLETED'
        AND o.branch_id = p_branch_id
        AND o.completed_at >= p_start_at AND o.completed_at < p_end_at
        AND (p_product_id IS NULL OR oi.product_id = p_product_id)
    ORDER BY o.completed_at DESC, o.order_code ASC, oi.id ASC
    LIMIT p_offset, p_limit;
END;

CREATE INDEX idx_od_order_status_completed ON od_order(status, completed_at);
