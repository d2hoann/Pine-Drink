package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.AttendanceEmployeeRate;
import com.hoandev.pinedrink.entity.AttendanceEmployeeRateId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Truy vấn và lưu dữ liệu đơn giá giờ theo tháng hiệu lực. */
@Repository
public interface AttendanceEmployeeRateRepository extends JpaRepository<AttendanceEmployeeRate, AttendanceEmployeeRateId> {

    /**
     * Tìm đơn giá giờ theo tháng hiệu lực theo định danh nhân viên chi nhánh và sắp xếp theo tháng bắt đầu áp
     * dụng, định danh nhân viên.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách đơn giá giờ theo tháng hiệu lực thỏa các điều kiện yêu cầu
     */
    List<AttendanceEmployeeRate> findByEmployeeBranchIdOrderByEffectiveMonthDescEmployeeIdAsc(String branchId);

    /**
     * Tạo hoặc cập nhật đơn giá giờ theo cặp nhân viên và tháng hiệu lực.
     *
     * @param employeeId định danh nhân viên
     * @param month tháng cần xử lý theo định dạng {@code yyyy-MM}
     * @param hourlyRate đơn giá lương tính theo giờ
     */
    @Modifying
    @Query(value = """
            INSERT INTO hr_employee_rate (employee_id, effective_month, hourly_rate)
            VALUES (:employeeId, :month, :hourlyRate)
            ON DUPLICATE KEY UPDATE hourly_rate = :hourlyRate
            """, nativeQuery = true)
    void upsert(String employeeId, LocalDate month, BigDecimal hourlyRate);
}
