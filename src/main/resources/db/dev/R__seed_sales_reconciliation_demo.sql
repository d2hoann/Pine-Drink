-- Dữ liệu dùng riêng cho profile dev. Ngày demo: 01/12/2026.
-- Giờ demo là giờ Việt Nam; DATETIME được lưu theo UTC như kết nối JDBC của dev.
SET @recon_demo_branch = _utf8mb4'54cd7b2e-8a77-431f-84ac-000000000001' COLLATE utf8mb4_unicode_ci;
SET @recon_demo_date = '2026-12-01';

START TRANSACTION;

INSERT INTO ce_branch (id, code, name, address, supports_pickup, supports_delivery, status)
VALUES (@recon_demo_branch, 'DEMO-QUY', 'Pine Drink Demo - Chốt quỹ', 'Địa chỉ giả lập để kiểm thử',
        FALSE, FALSE, 'MAINTENANCE')
ON DUPLICATE KEY UPDATE id = ce_branch.id;

INSERT INTO od_order (id, order_code, branch_id, customer_name, customer_phone, order_type, status,
                      payment_method, payment_status, subtotal_amount, total_amount, created_at, completed_at)
VALUES
    ('54cd7b2e-8a77-431f-84ac-000000000101', 'DEMO-QUY-01', @recon_demo_branch, 'Khách demo 01', '0000000000',
     'PICKUP', 'COMPLETED', 'CASH', 'PAID', 1850000, 1850000, TIMESTAMP(@recon_demo_date, '02:40:00'), TIMESTAMP(@recon_demo_date, '03:00:00')),
    ('54cd7b2e-8a77-431f-84ac-000000000102', 'DEMO-QUY-02', @recon_demo_branch, 'Khách demo 02', '0000000000',
     'PICKUP', 'COMPLETED', 'BANK_TRANSFER', 'PAID', 220000, 220000, TIMESTAMP(@recon_demo_date, '04:00:00'), TIMESTAMP(@recon_demo_date, '04:30:00')),
    ('54cd7b2e-8a77-431f-84ac-000000000103', 'DEMO-QUY-03', @recon_demo_branch, 'Khách demo 03', '0000000000',
     'PICKUP', 'COMPLETED', 'MOMO', 'PAID', 180000, 180000, TIMESTAMP(@recon_demo_date, '07:00:00'), TIMESTAMP(@recon_demo_date, '07:40:00')),
    ('54cd7b2e-8a77-431f-84ac-000000000104', 'DEMO-QUY-04', @recon_demo_branch, 'Khách demo 04', '0000000000',
     'DELIVERY', 'COMPLETED', 'COD', 'PAID', 100000, 100000, TIMESTAMP(@recon_demo_date, '09:00:00'), TIMESTAMP(@recon_demo_date, '10:00:00')),
    ('54cd7b2e-8a77-431f-84ac-000000000105', 'DEMO-QUY-05', @recon_demo_branch, 'Khách demo 05', '0000000000',
     'PICKUP', 'CANCELLED', 'MOMO', 'UNPAID', 50000, 50000, TIMESTAMP(@recon_demo_date, '11:00:00'), NULL)
ON DUPLICATE KEY UPDATE id = od_order.id;

INSERT INTO py_transaction (id, order_id, transaction_code, provider, payment_method, amount, status, paid_at, created_at)
SELECT CONCAT('54cd7b2e-8a77-431f-84ac-0000000002', RIGHT(o.id, 2)),
       o.id, CONCAT('GD-', o.order_code), o.payment_method, o.payment_method, o.total_amount,
       CASE WHEN o.payment_status = 'PAID' THEN 'PAID' ELSE 'PENDING' END,
       o.completed_at, o.created_at
FROM od_order o
WHERE o.branch_id = @recon_demo_branch AND o.order_code LIKE 'DEMO-QUY-0%'
ON DUPLICATE KEY UPDATE id = py_transaction.id;

COMMIT;
