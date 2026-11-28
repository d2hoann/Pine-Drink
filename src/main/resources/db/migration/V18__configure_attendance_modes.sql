CREATE TABLE hr_attendance_symbol (
    id CHAR(36) PRIMARY KEY,
    branch_id CHAR(36) NOT NULL,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    session_units DECIMAL(3,2) NOT NULL,
    paid_percent SMALLINT NOT NULL,
    worked BIT NOT NULL,
    active BIT NOT NULL,
    CONSTRAINT fk_hr_symbol_branch FOREIGN KEY (branch_id) REFERENCES ce_branch(id),
    UNIQUE KEY uk_hr_symbol_code (branch_id, code),
    CHECK (session_units IN (0.50, 1.00)),
    CHECK (paid_percent BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE hr_shift
    ADD COLUMN standard_break_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN grace_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_threshold_minutes SMALLINT NULL,
    ADD COLUMN overtime_percent SMALLINT NOT NULL DEFAULT 150;

ALTER TABLE hr_attendance_entry
    ADD COLUMN mode VARCHAR(12) NOT NULL DEFAULT 'HOUR',
    ADD COLUMN symbol_code VARCHAR(20) NULL,
    ADD COLUMN symbol_name VARCHAR(100) NULL,
    ADD COLUMN session_units DECIMAL(3,2) NOT NULL DEFAULT 0,
    ADD COLUMN paid_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN late_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN early_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_minutes SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_percent SMALLINT NOT NULL DEFAULT 100,
    ADD CONSTRAINT ck_hr_entry_mode CHECK (mode IN ('HOUR', 'SESSION'));

UPDATE hr_attendance_entry SET paid_minutes = work_minutes;

ALTER TABLE hr_payroll_line
    ADD COLUMN paid_minutes INT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_minutes INT NOT NULL DEFAULT 0,
    ADD COLUMN overtime_amount DECIMAL(18,0) NOT NULL DEFAULT 0;

UPDATE hr_payroll_line SET paid_minutes = work_minutes;
