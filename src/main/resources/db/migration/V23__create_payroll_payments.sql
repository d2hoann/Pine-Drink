CREATE TABLE hr_payroll_payment (
    id CHAR(36) NOT NULL PRIMARY KEY,
    payroll_line_id CHAR(36) NOT NULL,
    batch_id CHAR(36) NOT NULL,
    amount DECIMAL(18,0) NOT NULL,
    paid_on DATE NOT NULL,
    method VARCHAR(16) NOT NULL,
    note VARCHAR(255),
    recorded_at DATETIME NOT NULL,
    recorded_by CHAR(36) NOT NULL,
    UNIQUE KEY uk_hr_payroll_payment_line_batch (payroll_line_id, batch_id),
    CONSTRAINT fk_hr_payroll_payment_line FOREIGN KEY (payroll_line_id) REFERENCES hr_payroll_line(id),
    CONSTRAINT fk_hr_payroll_payment_actor FOREIGN KEY (recorded_by) REFERENCES ia_account(id),
    CHECK (amount > 0),
    CHECK (method IN ('CASH', 'BANK_TRANSFER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
