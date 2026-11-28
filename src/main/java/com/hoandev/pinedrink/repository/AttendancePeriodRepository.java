package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.AttendancePeriod;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu kỳ chấm công. */
@Repository
public interface AttendancePeriodRepository extends JpaRepository<AttendancePeriod, String> {

    /**
     * Tìm kỳ chấm công theo chi nhánh, tháng.
     *
     * @param branchId định danh chi nhánh
     * @param month tháng cần xử lý theo định dạng {@code yyyy-MM}
     * @return kỳ chấm công tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            select p from AttendancePeriod p
            left join fetch p.closedByAccount
            where p.branch.id = :branchId and p.periodMonth = :month
            """)
    Optional<AttendancePeriod> findByBranchAndMonth(String branchId, LocalDate month);

    /**
     * Đọc định danh chi nhánh từ kỳ chấm công được chỉ định.
     *
     * @param id định danh kỳ chấm công
     * @return kỳ chấm công tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("select p.branch.id from AttendancePeriod p where p.id = :id")
    Optional<String> findBranchIdById(String id);

    /**
     * Đọc kỳ chấm công theo định danh và khóa bản ghi trong giao dịch.
     *
     * @param id định danh kỳ chấm công
     * @return kỳ chấm công tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from AttendancePeriod p where p.id = :id")
    Optional<AttendancePeriod> findByIdForUpdate(String id);

    /**
     * Tạo kỳ công nếu chưa có bản ghi cho chi nhánh và tháng tương ứng.
     *
     * @param id định danh kỳ chấm công
     * @param branchId định danh chi nhánh
     * @param month tháng cần xử lý theo định dạng {@code yyyy-MM}
     */
    @Modifying
    @Query(value = """
            INSERT INTO hr_attendance_period (id, branch_id, period_month)
            VALUES (:id, :branchId, :month)
            ON DUPLICATE KEY UPDATE id = id
            """, nativeQuery = true)
    void insertIfAbsent(String id, String branchId, LocalDate month);
}
