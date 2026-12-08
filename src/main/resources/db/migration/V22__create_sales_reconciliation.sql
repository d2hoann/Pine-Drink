CREATE TABLE rp_cash_closing (
    id CHAR(36) NOT NULL PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    business_date DATE NOT NULL,
    opening_cash DECIMAL(18,2) NOT NULL,
    channels JSON NOT NULL,
    note VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    version BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    created_by CHAR(36) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    updated_by CHAR(36) NOT NULL,
    submitted_by_name VARCHAR(255) NOT NULL,
    submitted_at DATETIME(6) NOT NULL,
    approved_at DATETIME(6),
    approved_by CHAR(36),
    approved_by_name VARCHAR(255),
    UNIQUE KEY uk_rp_cash_closing_branch_date (branch_id, business_date),
    CONSTRAINT fk_rp_cash_closing_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    CHECK (opening_cash >= 0),
    CHECK (status IN ('PENDING', 'APPROVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_py_transaction_status_paid_order ON py_transaction(status, paid_at, order_id);

CREATE PROCEDURE sp_sales_reconciliation(
    IN p_branch_id CHAR(36), IN p_start_at DATETIME, IN p_end_at DATETIME
)
BEGIN
    SELECT CASE
               WHEN p.payment_method IN ('CASH', 'COD', 'BANK_TRANSFER', 'MOMO', 'VNPAY') THEN p.payment_method
               WHEN p.payment_method = 'VNPAY_QR' THEN 'VNPAY'
               ELSE 'OTHER'
           END AS channel,
           COUNT(*) AS transactionCount,
           SUM(p.amount) AS paidAmount
    FROM py_transaction p
    JOIN od_order o ON o.id = p.order_id
    WHERE o.branch_id = p_branch_id
      AND p.status = 'PAID'
      AND p.currency = 'VND'
      AND p.paid_at >= p_start_at
      AND p.paid_at < p_end_at
    GROUP BY channel;
END;

INSERT INTO ia_permission (id, code, name, module, description, status, created_at, updated_at) VALUES
    ('00000000-0000-0000-0000-0000000002d1', 'RECONCILIATION_VIEW', 'Xem đối soát bán hàng', 'RECONCILIATION', 'Xem giao dịch và lịch sử chốt quỹ tại chi nhánh', 'ACTIVE', NOW(), NOW()),
    ('00000000-0000-0000-0000-0000000002d2', 'RECONCILIATION_SUBMIT', 'Gửi phiếu chốt quỹ', 'RECONCILIATION', 'Ghi tiền thực nhận và gửi duyệt phiếu tại chi nhánh', 'ACTIVE', NOW(), NOW()),
    ('00000000-0000-0000-0000-0000000002d3', 'RECONCILIATION_APPROVE', 'Duyệt chốt quỹ', 'RECONCILIATION', 'Duyệt và khóa số liệu chốt quỹ tại chi nhánh', 'ACTIVE', NOW(), NOW());

INSERT INTO ia_role_permission (id, role_id, permission_id, status, created_at, updated_at)
SELECT UUID(), r.id, p.id, 'ACTIVE', NOW(), NOW()
FROM ia_role r
CROSS JOIN ia_permission p
WHERE (r.code = 'ADMIN' AND p.module = 'RECONCILIATION')
   OR (r.code = 'MANAGER' AND p.code IN ('RECONCILIATION_VIEW', 'RECONCILIATION_SUBMIT'));
