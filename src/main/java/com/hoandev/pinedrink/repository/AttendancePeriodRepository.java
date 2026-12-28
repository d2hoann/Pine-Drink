package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.enums.PayrollStatus;
import com.hoandev.pinedrink.entity.enums.AttendancePeriodStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.Collection;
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
     * Liệt kê các bảng chấm công trong khoảng tháng.
     *
     * @param branchIds các chi nhánh được phép xem
     * @param from tháng đầu
     * @param to tháng cuối
     * @param status trạng thái kỳ công, rỗng nghĩa là tất cả
     * @param pageable phần cần đọc
     * @return các kỳ công kèm chi nhánh và người chốt, mới nhất trước
     */
    @Query("""
            select p from AttendancePeriod p
            join fetch p.branch branch
            left join fetch p.closedByAccount
            where branch.id in :branchIds and p.periodMonth between :from and :to
              and (:status is null or p.status = :status)
            order by p.periodMonth desc, branch.name, p.id
            """)
    Page<AttendancePeriod> findAttendancePage(Collection<String> branchIds, LocalDate from, LocalDate to, AttendancePeriodStatus status, Pageable pageable);

    /**
     * Liệt kê các kỳ đã lập bảng lương.
     *
     * @param branchIds các chi nhánh được phép xem
     * @param from tháng đầu
     * @param to tháng cuối
     * @param status trạng thái bảng lương, rỗng nghĩa là tất cả
     * @param pageable phần cần đọc
     * @return các kỳ công kèm chi nhánh và người chốt, mới nhất trước
     */
    @Query("""
            select p from AttendancePeriod p
            join fetch p.branch branch
            left join fetch p.closedByAccount
            join Payroll payroll on payroll.period = p
            where branch.id in :branchIds and p.periodMonth between :from and :to
              and (:status is null or payroll.status = :status)
            order by p.periodMonth desc, branch.name, p.id
            """)
    Page<AttendancePeriod> findPayrollPage(Collection<String> branchIds, LocalDate from, LocalDate to, PayrollStatus status, Pageable pageable);

    /**
     * Liệt kê các kỳ có bảng lương đã xác nhận theo tình trạng thanh toán.
     *
     * @param branchIds các chi nhánh được phép xem
     * @param from tháng đầu
     * @param to tháng cuối
     * @param status tình trạng thanh toán, rỗng nghĩa là tất cả
     * @param pageable phần cần đọc
     * @return các kỳ công kèm chi nhánh và người chốt, mới nhất trước
     */
    @Query("""
            select p from AttendancePeriod p
            join fetch p.branch branch
            left join fetch p.closedByAccount
            join Payroll payroll on payroll.period = p
            where branch.id in :branchIds and p.periodMonth between :from and :to
              and payroll.status = com.hoandev.pinedrink.entity.enums.PayrollStatus.CONFIRMED
              and (:status is null or :status = case
                  when (select coalesce(sum(payment.amount), 0) from PayrollPayment payment where payment.payrollLine.payroll = payroll)
                      >= (select coalesce(sum(line.workAmount + line.overtimeAmount + line.allowance), 0) from PayrollLine line where line.payroll = payroll)
                      then 'PAID'
                  when (select count(payment.id) from PayrollPayment payment where payment.payrollLine.payroll = payroll) > 0 then 'PARTIAL'
                  else 'UNPAID' end)
            order by p.periodMonth desc, branch.name, p.id
            """)
    Page<AttendancePeriod> findPaymentPage(Collection<String> branchIds, LocalDate from, LocalDate to, String status, Pageable pageable);

    /**
     * Liệt kê các kỳ đã chốt công nhưng chưa lập bảng lương.
     *
     * @param branchIds các chi nhánh được phép xem
     * @param from tháng đầu
     * @param to tháng cuối
     * @param pageable phần cần đọc
     * @return các kỳ công kèm chi nhánh và người chốt, mới nhất trước
     */
    @Query("""
            select p from AttendancePeriod p
            join fetch p.branch branch
            left join fetch p.closedByAccount
            where branch.id in :branchIds and p.periodMonth between :from and :to
              and p.status = com.hoandev.pinedrink.entity.enums.AttendancePeriodStatus.CLOSED
              and not exists (select payroll.id from Payroll payroll where payroll.period = p)
            order by p.periodMonth desc, branch.name, p.id
            """)
    Page<AttendancePeriod> findPendingPayrollPage(Collection<String> branchIds, LocalDate from, LocalDate to, Pageable pageable);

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
