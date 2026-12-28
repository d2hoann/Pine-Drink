package com.hoandev.pinedrink.repository;

import java.util.Collection;
import com.hoandev.pinedrink.entity.AttendanceEntry;
import com.hoandev.pinedrink.repository.result.AttendanceSummaryResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu dòng chấm công của nhân viên theo ngày và ca. */
@Repository
public interface AttendanceEntryRepository extends JpaRepository<AttendanceEntry, String> {

    /**
     * Đọc dòng chấm công của nhân viên theo ngày và ca cùng các quan hệ cần thiết của kỳ công.
     *
     * @param periodId định danh kỳ chấm công
     * @return danh sách dòng chấm công của nhân viên theo ngày và ca thỏa các điều kiện yêu cầu
     */
    @Query("""
            select e from AttendanceEntry e
            join fetch e.employee employee
            join fetch employee.account account
            join fetch e.shift
            left join fetch e.updatedByAccount
            where e.period.id = :periodId
            order by e.workDate desc, e.inTime, account.fullName, e.id
            """)
    List<AttendanceEntry> findByPeriodWithDetails(String periodId);

    /**
     * Tìm dòng chấm công của nhân viên theo ngày và ca theo định danh bản ghi, định danh kỳ chấm công.
     *
     * @param id định danh dòng chấm công của nhân viên theo ngày và ca
     * @param periodId định danh kỳ chấm công
     * @return dòng chấm công của nhân viên theo ngày và ca tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<AttendanceEntry> findByIdAndPeriodId(String id, String periodId);

    /**
     * Tìm dòng chấm công của nhân viên theo ngày và ca theo định danh kỳ chấm công, định danh nhân viên, ngày
     * làm việc.
     *
     * @param periodId định danh kỳ chấm công
     * @param employeeId định danh nhân viên
     * @param workDate ngày làm việc
     * @return danh sách dòng chấm công của nhân viên theo ngày và ca thỏa các điều kiện yêu cầu
     */
    List<AttendanceEntry> findByPeriodIdAndEmployeeIdAndWorkDate(String periodId, String employeeId, LocalDate workDate);

    /**
     * Kiểm tra sự tồn tại của dòng chấm công của nhân viên theo ngày và ca theo định danh kỳ chấm công.
     *
     * @param periodId định danh kỳ chấm công
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByPeriodId(String periodId);

    /**
     * Cộng dồn số liệu công theo từng kỳ.
     *
     * @param periodIds định danh các kỳ công
     * @return số liệu của những kỳ đã có dòng công
     */
    @Query("""
            select e.period.id as periodId, count(distinct e.employee.id) as employees, count(e.id) as shifts,
                   sum(case when e.status = com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus.ABSENT then 1 else 0 end) as absentShifts,
                   sum(e.workMinutes) as workMinutes, sum(e.paidMinutes) as paidMinutes,
                   sum(e.overtimeMinutes) as overtimeMinutes
            from AttendanceEntry e
            where e.period.id in :periodIds
            group by e.period.id
            """)
    List<PeriodTotals> sumByPeriodIds(Collection<String> periodIds);

    /** Số liệu công cộng dồn của một kỳ. */
    interface PeriodTotals {
        String getPeriodId();
        long getEmployees();
        long getShifts();
        long getAbsentShifts();
        long getWorkMinutes();
        long getPaidMinutes();
        long getOvertimeMinutes();
    }

    /**
     * Tổng hợp chỉ số công, phút hưởng lương và tăng ca theo từng nhân viên trong kỳ.
     *
     * @param periodId định danh kỳ chấm công
     * @return danh sách dòng chấm công của nhân viên theo ngày và ca thỏa các điều kiện yêu cầu
     */
    @Query("""
            select employee.id as employeeId, account.fullName as employeeName, employee.externalCode as externalCode,
                   sum(case when e.status = com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus.WORKED then 1 else 0 end) as workedShifts,
                   sum(case when e.status = com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus.ABSENT then 1 else 0 end) as absentShifts,
                   sum(e.workMinutes) as workMinutes,
                   sum(e.sessionUnits) as sessionUnits,
                   sum(case when e.mode = com.hoandev.pinedrink.entity.enums.AttendanceMode.HOUR then e.workMinutes else 0 end) as hourlyMinutes,
                   sum(e.paidMinutes) as paidMinutes, sum(e.lateMinutes) as lateMinutes,
                   sum(e.earlyMinutes) as earlyMinutes, sum(e.overtimeMinutes) as overtimeMinutes,
                   sum(e.overtimeMinutes * e.overtimePercent) as weightedOvertimeMinutes
            from AttendanceEntry e
            join e.employee employee
            join employee.account account
            where e.period.id = :periodId
            group by employee.id, account.fullName, employee.externalCode
            order by account.fullName, employee.id
            """)
    List<AttendanceSummaryResult> summarizeByPeriod(String periodId);
}
