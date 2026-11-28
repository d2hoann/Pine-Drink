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

import java.time.LocalTime;

/** Dữ liệu lưu trữ cho ca làm việc. */
@Getter
@Setter
@Entity
@Table(name = "hr_shift")
public class AttendanceShift {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "CHAR(36)")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false, columnDefinition = "CHAR(36)")
    private Branch branch;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "external_code", nullable = false, length = 50)
    private String externalCode;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "standard_break_minutes", nullable = false)
    private short standardBreakMinutes;

    @Column(name = "grace_minutes", nullable = false)
    private short graceMinutes;

    @Column(name = "overtime_threshold_minutes")
    private Short overtimeThresholdMinutes;

    @Column(name = "overtime_percent", nullable = false)
    private short overtimePercent = 150;
}
