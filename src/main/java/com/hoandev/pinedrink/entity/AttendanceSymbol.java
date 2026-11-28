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

/** Dữ liệu lưu trữ cho ký hiệu chấm công theo buổi. */
@Getter
@Setter
@Entity
@Table(name = "hr_attendance_symbol")
public class AttendanceSymbol {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false, columnDefinition = "CHAR(36)")
    private Branch branch;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "session_units", nullable = false, precision = 3, scale = 2)
    private BigDecimal sessionUnits;

    @Column(name = "paid_percent", nullable = false)
    private short paidPercent;

    @Column(nullable = false)
    private boolean worked;

    @Column(nullable = false)
    private boolean active;
}
