-- Configure the demo branch and add session examples to its existing open attendance period.
SET @attendance_demo_prefix = '1a9c1a51-ac45-43be-b111-000000000';
SET @attendance_demo_branch = CONCAT(@attendance_demo_prefix, '001');
SET @attendance_demo_period = CONCAT(@attendance_demo_prefix, '003');

START TRANSACTION;

INSERT INTO hr_attendance_symbol (id, branch_id, code, name, session_units, paid_percent, worked, active)
VALUES
    (CONCAT(@attendance_demo_prefix, '061'), @attendance_demo_branch, 'LC', 'Làm đủ buổi', 1.00, 100, 1, 1),
    (CONCAT(@attendance_demo_prefix, '062'), @attendance_demo_branch, 'NC', 'Làm nửa buổi', 0.50, 100, 1, 1),
    (CONCAT(@attendance_demo_prefix, '063'), @attendance_demo_branch, 'NP', 'Nghỉ có hưởng lương', 1.00, 100, 0, 1),
    (CONCAT(@attendance_demo_prefix, '064'), @attendance_demo_branch, 'V', 'Vắng không hưởng lương', 1.00, 0, 0, 1)
ON DUPLICATE KEY UPDATE id = hr_attendance_symbol.id;

INSERT INTO hr_attendance_entry (
    id, period_id, employee_id, shift_id, work_date, in_time, out_time, break_minutes, work_minutes,
    status, source, created_by, mode, symbol_code, symbol_name, session_units, paid_minutes
)
SELECT CONCAT(@attendance_demo_prefix, fixture.entry_number), period.id,
       CONCAT(@attendance_demo_prefix, fixture.employee_number), CONCAT(@attendance_demo_prefix, '040'),
       fixture.work_date, fixture.in_time, fixture.out_time, 0, fixture.work_minutes,
       fixture.status, 'MANUAL', CONCAT(@attendance_demo_prefix, '010'), 'SESSION', fixture.symbol_code,
       fixture.symbol_name, fixture.session_units, fixture.paid_minutes
FROM hr_attendance_period period
CROSS JOIN (
    SELECT '070' AS entry_number, '030' AS employee_number, '2026-11-09' AS work_date,
           '08:00:00' AS in_time, '12:00:00' AS out_time, 240 AS work_minutes, 'WORKED' AS status,
           'LC' AS symbol_code, 'Làm đủ buổi' AS symbol_name, 1.00 AS session_units, 240 AS paid_minutes
    UNION ALL SELECT '071', '031', '2026-11-09', '08:00:00', '12:00:00', 120, 'WORKED', 'NC', 'Làm nửa buổi', 0.50, 120
    UNION ALL SELECT '072', '032', '2026-11-10', '08:00:00', '12:00:00', 0, 'ABSENT', 'NP', 'Nghỉ có hưởng lương', 1.00, 240
    UNION ALL SELECT '073', '032', '2026-11-11', NULL, NULL, 0, 'ABSENT', 'V', 'Vắng không hưởng lương', 1.00, 0
) fixture
WHERE period.id = CONVERT(@attendance_demo_period USING utf8mb4) COLLATE utf8mb4_unicode_ci
  AND period.status = 'OPEN'
ON DUPLICATE KEY UPDATE id = hr_attendance_entry.id;

COMMIT;
