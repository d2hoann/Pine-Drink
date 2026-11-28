package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.AttendanceShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu ca làm việc. */
@Repository
public interface AttendanceShiftRepository extends JpaRepository<AttendanceShift, String> {

    /**
     * Tìm ca làm việc theo định danh chi nhánh và sắp xếp theo Start giờ, mã.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách ca làm việc thỏa các điều kiện yêu cầu
     */
    List<AttendanceShift> findByBranchIdOrderByStartTimeAscCodeAsc(String branchId);

    /**
     * Tìm ca làm việc theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh ca làm việc
     * @param branchId định danh chi nhánh
     * @return ca làm việc tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<AttendanceShift> findByIdAndBranchId(String id, String branchId);
}
