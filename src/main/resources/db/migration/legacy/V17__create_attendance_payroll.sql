CREATE TABLE hr_employee (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    account_id CHAR(36) NOT NULL,
    external_code VARCHAR(50) NOT NULL,
    CONSTRAINT fk_hr_employee_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    CONSTRAINT fk_hr_employee_account FOREIGN KEY (account_id) REFERENCES ia_account(id),
    UNIQUE KEY uk_hr_employee_account (branch_id, account_id),
    UNIQUE KEY uk_hr_employee_code (branch_id, external_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_employee_rate (
    employee_id CHAR(36) NOT NULL,
    effective_month DATE NOT NULL,
    hourly_rate DECIMAL(12,0) NOT NULL,
    PRIMARY KEY (employee_id, effective_month),
    CONSTRAINT fk_hr_rate_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    CHECK (hourly_rate > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_shift (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    external_code VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT fk_hr_shift_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_shift_code (branch_id, code),
    UNIQUE KEY uk_hr_shift_external (branch_id, external_code),
    CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_attendance_period (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    period_month DATE NOT NULL,
    status VARCHAR(12) NOT NULL DEFAULT 'OPEN',
    closed_at DATETIME NULL,
    closed_by CHAR(36) NULL,
    CONSTRAINT fk_hr_period_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_period_month (branch_id, period_month),
    CHECK (status IN ('OPEN', 'CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_attendance_entry (
    id CHAR(36) PRIMARY KEY,
    period_id CHAR(36) NOT NULL,
    employee_id CHAR(36) NOT NULL,
    shift_id CHAR(36) NOT NULL,
    work_date DATE NOT NULL,
    in_time TIME NULL,
    out_time TIME NULL,
    break_minutes SMALLINT NOT NULL,
    work_minutes SMALLINT NOT NULL,
    status VARCHAR(12) NOT NULL,
    source VARCHAR(12) NOT NULL,
    correction_reason VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NOT NULL,
    updated_at DATETIME NULL,
    updated_by CHAR(36) NULL,
    CONSTRAINT fk_hr_entry_period FOREIGN KEY (period_id) REFERENCES hr_attendance_period(id),
    CONSTRAINT fk_hr_entry_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    CONSTRAINT fk_hr_entry_shift FOREIGN KEY (shift_id) REFERENCES hr_shift(id),
    UNIQUE KEY uk_hr_entry_shift (period_id, employee_id, work_date, shift_id),
    CHECK (status IN ('WORKED', 'ABSENT')),
    CHECK (source IN ('EXCEL', 'MANUAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_payroll (
    id CHAR(36) PRIMARY KEY,
    period_id CHAR(36) NOT NULL,
    status VARCHAR(12) NOT NULL DEFAULT 'DRAFT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by CHAR(36) NOT NULL,
    confirmed_at DATETIME NULL,
    confirmed_by CHAR(36) NULL,
    CONSTRAINT fk_hr_payroll_period FOREIGN KEY (period_id) REFERENCES hr_attendance_period(id),
    UNIQUE KEY uk_hr_payroll_period (period_id),
    CHECK (status IN ('DRAFT', 'CONFIRMED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE hr_payroll_line (
    id CHAR(36) PRIMARY KEY,
    payroll_id CHAR(36) NOT NULL,
    employee_id CHAR(36) NOT NULL,
    employee_name VARCHAR(150) NOT NULL,
    employee_code VARCHAR(50) NOT NULL,
    work_minutes INT NOT NULL,
    hourly_rate DECIMAL(12,0) NOT NULL,
    work_amount DECIMAL(18,0) NOT NULL,
    allowance DECIMAL(12,0) NOT NULL DEFAULT 0,
    CONSTRAINT fk_hr_payroll_line_header FOREIGN KEY (payroll_id) REFERENCES hr_payroll(id),
    CONSTRAINT fk_hr_payroll_line_employee FOREIGN KEY (employee_id) REFERENCES hr_employee(id),
    UNIQUE KEY uk_hr_payroll_line_employee (payroll_id, employee_id),
    CHECK (allowance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO ia_permission (id, code, name, module, description, status)
VALUES
    (UUID(), 'ATTENDANCE_VIEW', 'View attendance', 'ATTENDANCE', 'View shifts and attendance periods', 'ACTIVE'),
    (UUID(), 'ATTENDANCE_MANAGE', 'Manage attendance', 'ATTENDANCE', 'Configure shifts, import attendance, and close periods', 'ACTIVE'),
    (UUID(), 'PAYROLL_VIEW', 'View payroll', 'PAYROLL', 'View pay rates and monthly payrolls', 'ACTIVE'),
    (UUID(), 'PAYROLL_MANAGE', 'Manage payroll', 'PAYROLL', 'Set pay rates, generate and confirm payrolls', 'ACTIVE');

INSERT INTO ia_role_permission (id, role_id, permission_id, status)
SELECT UUID(), r.id, p.id, 'ACTIVE'
FROM ia_role r CROSS JOIN ia_permission p
WHERE (r.code = 'ADMIN' AND p.code IN ('ATTENDANCE_VIEW', 'ATTENDANCE_MANAGE', 'PAYROLL_VIEW', 'PAYROLL_MANAGE'))
   OR (r.code = 'MANAGER' AND p.code IN ('ATTENDANCE_VIEW', 'ATTENDANCE_MANAGE'));
