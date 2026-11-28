package com.hoandev.pinedrink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dữ liệu lưu trữ cho đơn giá giờ theo tháng hiệu lực. */
@Getter
@Setter
@Entity
@Table(name = "hr_employee_rate")
@IdClass(AttendanceEmployeeRateId.class)
public class AttendanceEmployeeRate {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, columnDefinition = "CHAR(36)")
    private AttendanceEmployee employee;

    @Id
    @Column(name = "effective_month", nullable = false)
    private LocalDate effectiveMonth;

    @Column(name = "hourly_rate", nullable = false, precision = 12, scale = 0)
    private BigDecimal hourlyRate;
}
