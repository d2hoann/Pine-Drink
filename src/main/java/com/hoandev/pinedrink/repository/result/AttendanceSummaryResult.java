package com.hoandev.pinedrink.repository.result;

import java.math.BigDecimal;

/** Dữ liệu tổng hợp công theo nhân viên được ánh xạ trực tiếp từ truy vấn. */
public interface AttendanceSummaryResult {

    /**
     * Trả về định danh nhân viên.
     *
     * @return định danh nhân viên
     */
    String getEmployeeId();

    /**
     * Trả về tên nhân viên.
     *
     * @return tên nhân viên
     */
    String getEmployeeName();

    /**
     * Trả về mã chấm công bên nguồn.
     *
     * @return mã đã được đọc hoặc chuẩn hóa
     */
    String getExternalCode();

    /**
     * Trả về số ca đã làm.
     *
     * @return số ca có ghi nhận làm việc
     */
    long getWorkedShifts();

    /**
     * Trả về số ca nghỉ hoặc vắng.
     *
     * @return số ca ghi nghỉ hoặc vắng
     */
    long getAbsentShifts();

    /**
     * Trả về số phút làm việc.
     *
     * @return số phút được tính
     */
    long getWorkMinutes();

    /**
     * Trả về số buổi công quy đổi.
     *
     * @return tổng số buổi công quy đổi
     */
    BigDecimal getSessionUnits();

    /**
     * Trả về số phút công theo giờ.
     *
     * @return số phút được tính
     */
    long getHourlyMinutes();

    /**
     * Trả về số phút hưởng lương.
     *
     * @return số phút được tính
     */
    long getPaidMinutes();

    /**
     * Trả về số phút đi trễ.
     *
     * @return số phút được tính
     */
    long getLateMinutes();

    /**
     * Trả về số phút về sớm.
     *
     * @return số phút được tính
     */
    long getEarlyMinutes();

    /**
     * Trả về số phút tăng ca.
     *
     * @return số phút được tính
     */
    long getOvertimeMinutes();

    /**
     * Trả về số phút tăng ca đã nhân hệ số.
     *
     * @return số phút được tính
     */
    long getWeightedOvertimeMinutes();
}
