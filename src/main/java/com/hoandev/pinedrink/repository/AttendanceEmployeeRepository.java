package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.AttendanceEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu nhân viên chấm công. */
@Repository
public interface AttendanceEmployeeRepository extends JpaRepository<AttendanceEmployee, String> {

    /**
     * Tìm nhân viên chấm công theo chi nhánh và sắp xếp theo tên.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách nhân viên chấm công thỏa các điều kiện yêu cầu
     */
    @Query("""
            select e from AttendanceEmployee e
            join fetch e.account a
            where e.branch.id = :branchId
            order by a.fullName, e.id
            """)
    List<AttendanceEmployee> findByBranchOrderByName(String branchId);

    /**
     * Tìm nhân viên chấm công theo định danh chi nhánh, định danh tài khoản.
     *
     * @param branchId định danh chi nhánh
     * @param accountId định danh tài khoản
     * @return nhân viên chấm công tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<AttendanceEmployee> findByBranchIdAndAccountId(String branchId, String accountId);

    /**
     * Tìm nhân viên chấm công theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh nhân viên chấm công
     * @param branchId định danh chi nhánh
     * @return nhân viên chấm công tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<AttendanceEmployee> findByIdAndBranchId(String id, String branchId);
}
