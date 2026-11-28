-- Báo cáo bảng kê chi tiết bán hàng theo thời điểm hoàn tất đơn.
DROP PROCEDURE IF EXISTS sp_report_sales_detail;

CREATE PROCEDURE sp_report_sales_detail(
    IN p_branch_id CHAR(36),
    IN p_from_date DATE,
    IN p_to_date DATE,
    IN p_product_id CHAR(36),
    IN p_offset INT,
    IN p_limit INT
)
BEGIN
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
        COALESCE(SUM(oi.total_price) OVER(), 0) AS reportTotal
    FROM od_order o
    JOIN od_order_item oi ON oi.order_id = o.id
    JOIN ce_branch b ON b.id = o.branch_id
    WHERE o.status = 'COMPLETED'
        AND o.branch_id = p_branch_id
        AND o.completed_at >= p_from_date
        AND o.completed_at < DATE_ADD(p_to_date, INTERVAL 1 DAY)
        AND (p_product_id IS NULL OR oi.product_id = p_product_id)
    ORDER BY o.completed_at DESC, o.order_code ASC, oi.id ASC
    LIMIT p_offset, p_limit;
END;

CREATE INDEX idx_od_order_branch_status_completed
    ON od_order(branch_id, status, completed_at);
