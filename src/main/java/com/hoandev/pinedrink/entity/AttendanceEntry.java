package com.hoandev.pinedrink.entity;

import com.hoandev.pinedrink.entity.enums.AttendanceEntrySource;
import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Dữ liệu lưu trữ cho dòng chấm công của nhân viên theo ngày và ca. */
@Getter
@Setter
@Entity
@Table(name = "hr_attendance_entry")
public class AttendanceEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "period_id", nullable = false, columnDefinition = "CHAR(36)")
    private AttendancePeriod period;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, columnDefinition = "CHAR(36)")
    private AttendanceEmployee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false, columnDefinition = "CHAR(36)")
    private AttendanceShift shift;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "in_time")
    private LocalTime inTime;

    @Column(name = "out_time")
    private LocalTime outTime;

    @Column(name = "break_minutes", nullable = false)
    private short breakMinutes;

    @Column(name = "work_minutes", nullable = false)
    private short workMinutes;

    @Column(name = "symbol_code", length = 20)
    private String symbolCode;

    @Column(name = "symbol_name", length = 100)
    private String symbolName;

    @Column(name = "session_units", nullable = false, precision = 3, scale = 2)
    private BigDecimal sessionUnits = BigDecimal.ZERO;

    @Column(name = "paid_minutes", nullable = false)
    private short paidMinutes;

    @Column(name = "late_minutes", nullable = false)
    private short lateMinutes;

    @Column(name = "early_minutes", nullable = false)
    private short earlyMinutes;

    @Column(name = "overtime_minutes", nullable = false)
    private short overtimeMinutes;

    @Column(name = "overtime_percent", nullable = false)
    private short overtimePercent = 100;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "mode", nullable = false, length = 12)
    private AttendanceMode mode = AttendanceMode.HOUR;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 12)
    private AttendanceEntryStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "source", nullable = false, length = 12)
    private AttendanceEntrySource source;

    @Column(name = "correction_reason", length = 255)
    private String correctionReason;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, columnDefinition = "CHAR(36)", updatable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", columnDefinition = "CHAR(36)")
    private String updatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", insertable = false, updatable = false, columnDefinition = "CHAR(36)")
    private Account updatedByAccount;
}
