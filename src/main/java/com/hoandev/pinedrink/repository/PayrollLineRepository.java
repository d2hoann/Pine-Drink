package com.hoandev.pinedrink.repository;

import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import com.hoandev.pinedrink.entity.PayrollLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu dòng lương của nhân viên. */
@Repository
public interface PayrollLineRepository extends JpaRepository<PayrollLine, String> {
    List<PayrollLine> findByPayrollIdAndIdIn(String payrollId, Collection<String> ids);

    /**
     * Cộng tiền phải trả theo từng bảng lương.
     *
     * @param payrollIds định danh các bảng lương
     * @return số nhân viên và tổng tiền của từng bảng lương
     */
    @Query("""
            select l.payroll.id as payrollId, count(l.id) as employees,
                   sum(l.workAmount + l.overtimeAmount + l.allowance) as total
            from PayrollLine l
            where l.payroll.id in :payrollIds
            group by l.payroll.id
            """)
    List<PayrollTotal> sumByPayrollIds(Collection<String> payrollIds);

    /** Số nhân viên và tổng tiền của một bảng lương. */
    interface PayrollTotal {
        String getPayrollId();
        long getEmployees();
        BigDecimal getTotal();
    }

    /**
     * Tìm dòng lương của nhân viên theo định danh bảng lương và sắp xếp theo tên nhân viên, định danh bản ghi.
     *
     * @param payrollId định danh bảng lương
     * @return danh sách dòng lương của nhân viên thỏa các điều kiện yêu cầu
     */
    List<PayrollLine> findByPayrollIdOrderByEmployeeNameAscIdAsc(String payrollId);

    /**
     * Tìm dòng lương của nhân viên theo định danh bản ghi, định danh bảng lương.
     *
     * @param id định danh dòng lương của nhân viên
     * @param payrollId định danh bảng lương
     * @return dòng lương của nhân viên tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<PayrollLine> findByIdAndPayrollId(String id, String payrollId);
}
