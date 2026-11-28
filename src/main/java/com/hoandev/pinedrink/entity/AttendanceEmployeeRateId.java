package com.hoandev.pinedrink.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/** Dữ liệu lưu trữ cho khóa nhân viên và tháng hiệu lực của đơn giá. */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class AttendanceEmployeeRateId implements Serializable {
    private String employee;
    private LocalDate effectiveMonth;
}
