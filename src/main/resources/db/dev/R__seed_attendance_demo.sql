-- Local Pine Drink attendance fixtures. Stable IDs also match the initial local demo.
SET @attendance_demo_prefix = '1a9c1a51-ac45-43be-b111-000000000';
SET @attendance_demo_month = DATE('2026-11-01');
SET @attendance_demo_branch = CONCAT(@attendance_demo_prefix, '001');
SET @attendance_demo_scope = CONCAT(@attendance_demo_prefix, '002');
SET @attendance_demo_period = CONCAT(@attendance_demo_prefix, '003');
SET @attendance_demo_an = CONCAT(@attendance_demo_prefix, '010');
SET @attendance_demo_binh = CONCAT(@attendance_demo_prefix, '011');
SET @attendance_demo_chi = CONCAT(@attendance_demo_prefix, '012');
SET @attendance_demo_staff_role = (SELECT id FROM ia_role WHERE code = 'DELIVERY');
SET @attendance_demo_employee_an = CONCAT(@attendance_demo_prefix, '030');
SET @attendance_demo_employee_binh = CONCAT(@attendance_demo_prefix, '031');
SET @attendance_demo_employee_chi = CONCAT(@attendance_demo_prefix, '032');
SET @attendance_demo_morning = CONCAT(@attendance_demo_prefix, '040');
SET @attendance_demo_evening = CONCAT(@attendance_demo_prefix, '041');

START TRANSACTION;

INSERT INTO ce_branch (id, code, name, address, supports_pickup, supports_delivery, status)
VALUES (@attendance_demo_branch, 'DEMO-CC', 'Pine Drink Demo - Chấm công', 'Địa chỉ giả lập để kiểm thử',
        FALSE, FALSE, 'MAINTENANCE')
ON DUPLICATE KEY UPDATE id = ce_branch.id;

INSERT INTO ia_scope (id, scope_type, branch_id)
VALUES (@attendance_demo_scope, 'BRANCH', @attendance_demo_branch)
ON DUPLICATE KEY UPDATE id = ia_scope.id;

INSERT INTO ia_account (id, username, password, has_local_password, full_name, email)
VALUES
    (@attendance_demo_an, 'hr-demo-an', '', FALSE, 'An Demo', 'hr-demo-an@example.test'),
    (@attendance_demo_binh, 'hr-demo-binh', '', FALSE, 'Bình Demo', 'hr-demo-binh@example.test'),
    (@attendance_demo_chi, 'hr-demo-chi', '', FALSE, 'Chi Demo', 'hr-demo-chi@example.test')
ON DUPLICATE KEY UPDATE id = ia_account.id;

INSERT INTO ia_account_role_assignment (id, account_id, role_id, scope_id)
VALUES
    (CONCAT(@attendance_demo_prefix, '020'), @attendance_demo_an, @attendance_demo_staff_role, @attendance_demo_scope),
    (CONCAT(@attendance_demo_prefix, '021'), @attendance_demo_binh, @attendance_demo_staff_role, @attendance_demo_scope),
    (CONCAT(@attendance_demo_prefix, '022'), @attendance_demo_chi, @attendance_demo_staff_role, @attendance_demo_scope)
ON DUPLICATE KEY UPDATE id = ia_account_role_assignment.id;

INSERT INTO hr_employee (id, branch_id, account_id, external_code)
VALUES
    (@attendance_demo_employee_an, @attendance_demo_branch, @attendance_demo_an, 'DEMO01'),
    (@attendance_demo_employee_binh, @attendance_demo_branch, @attendance_demo_binh, 'DEMO02'),
    (@attendance_demo_employee_chi, @attendance_demo_branch, @attendance_demo_chi, 'DEMO03')
ON DUPLICATE KEY UPDATE id = hr_employee.id;

INSERT INTO hr_employee_rate (employee_id, effective_month, hourly_rate)
VALUES
    (@attendance_demo_employee_an, @attendance_demo_month, 25000),
    (@attendance_demo_employee_binh, @attendance_demo_month, 28000),
    (@attendance_demo_employee_chi, @attendance_demo_month, 30000)
ON DUPLICATE KEY UPDATE employee_id = hr_employee_rate.employee_id;

INSERT INTO hr_shift (id, branch_id, code, name, external_code, start_time, end_time)
VALUES
    (@attendance_demo_morning, @attendance_demo_branch, 'SANG', 'Ca sáng', 'SANG', '08:00:00', '12:00:00'),
    (@attendance_demo_evening, @attendance_demo_branch, 'TOI', 'Ca tối', 'TOI', '17:00:00', '22:00:00')
ON DUPLICATE KEY UPDATE id = hr_shift.id;

INSERT INTO hr_attendance_period (id, branch_id, period_month, status)
VALUES (@attendance_demo_period, @attendance_demo_branch, @attendance_demo_month, 'OPEN')
ON DUPLICATE KEY UPDATE id = hr_attendance_period.id;

-- Skip existing entries and respect a period the user has already closed.
INSERT INTO hr_attendance_entry (
    id, period_id, employee_id, shift_id, work_date, in_time, out_time, break_minutes, work_minutes, status, source, created_by,
    paid_minutes
)
SELECT CONCAT(@attendance_demo_prefix, fixture.entry_number), period.id, fixture.employee_id, fixture.shift_id,
       fixture.work_date, fixture.in_time, fixture.out_time, fixture.break_minutes,
       COALESCE(TIME_TO_SEC(TIMEDIFF(fixture.out_time, fixture.in_time)) DIV 60 - fixture.break_minutes, 0),
       IF(fixture.in_time IS NULL, 'ABSENT', 'WORKED'), 'MANUAL', @attendance_demo_an,
       COALESCE(TIME_TO_SEC(TIMEDIFF(fixture.out_time, fixture.in_time)) DIV 60 - fixture.break_minutes, 0)
FROM hr_attendance_period period
CROSS JOIN (
    SELECT '050' AS entry_number, @attendance_demo_employee_an AS employee_id, @attendance_demo_morning AS shift_id,
           '2026-11-05' AS work_date, '08:00:00' AS in_time, '12:00:00' AS out_time, 0 AS break_minutes
    UNION ALL SELECT '051', @attendance_demo_employee_an, @attendance_demo_evening, '2026-11-05', '17:10:00', '21:55:00', 0
    UNION ALL SELECT '052', @attendance_demo_employee_an, @attendance_demo_morning, '2026-11-06', NULL, NULL, 0
    UNION ALL SELECT '053', @attendance_demo_employee_binh, @attendance_demo_morning, '2026-11-05', '08:10:00', '12:00:00', 20
    UNION ALL SELECT '054', @attendance_demo_employee_binh, @attendance_demo_morning, '2026-11-07', '08:00:00', '12:00:00', 0
    UNION ALL SELECT '055', @attendance_demo_employee_chi, @attendance_demo_evening, '2026-11-05', '17:00:00', '22:00:00', 30
    UNION ALL SELECT '056', @attendance_demo_employee_chi, @attendance_demo_morning, '2026-11-08', '08:00:00', '12:00:00', 0
) fixture
WHERE period.id = CONVERT(@attendance_demo_period USING utf8mb4) COLLATE utf8mb4_unicode_ci
  AND period.status = 'OPEN'
ON DUPLICATE KEY UPDATE id = hr_attendance_entry.id;

COMMIT;
