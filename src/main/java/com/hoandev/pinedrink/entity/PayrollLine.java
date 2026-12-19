package com.hoandev.pinedrink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** Dữ liệu lưu trữ cho dòng lương của nhân viên. */
@Getter
@Setter
@Entity
@Table(name = "hr_payroll_line")
public class PayrollLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_id", nullable = false, columnDefinition = "CHAR(36)")
    private Payroll payroll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, columnDefinition = "CHAR(36)")
    private AttendanceEmployee employee;

    @Column(name = "employee_name", nullable = false, length = 150)
    private String employeeName;

    @Column(name = "employee_code", nullable = false, length = 50)
    private String employeeCode;

    @Column(name = "work_minutes", nullable = false)
    private int workMinutes;

    @Column(name = "paid_minutes", nullable = false)
    private int paidMinutes;

    @Column(name = "overtime_minutes", nullable = false)
    private int overtimeMinutes;

    @Column(name = "overtime_amount", nullable = false, precision = 18, scale = 0)
    private BigDecimal overtimeAmount = BigDecimal.ZERO;

    @Column(name = "hourly_rate", nullable = false, precision = 12, scale = 0)
    private BigDecimal hourlyRate;

    @Column(name = "work_amount", nullable = false, precision = 18, scale = 0)
    private BigDecimal workAmount;

    @Column(name = "allowance", nullable = false, precision = 12, scale = 0)
    private BigDecimal allowance = BigDecimal.ZERO;

    public BigDecimal total() {
        return workAmount.add(overtimeAmount).add(allowance);
    }
}
