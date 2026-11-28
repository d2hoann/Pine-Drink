package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.AttendanceSymbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu ký hiệu chấm công theo buổi. */
@Repository
public interface AttendanceSymbolRepository extends JpaRepository<AttendanceSymbol, String> {

    /**
     * Tìm ký hiệu chấm công theo buổi theo định danh chi nhánh và sắp xếp theo mã.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách ký hiệu chấm công theo buổi thỏa các điều kiện yêu cầu
     */
    List<AttendanceSymbol> findByBranchIdOrderByCode(String branchId);

    /**
     * Tìm ký hiệu chấm công theo buổi theo định danh chi nhánh, mã.
     *
     * @param branchId định danh chi nhánh
     * @param code mã
     * @return ký hiệu chấm công theo buổi tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<AttendanceSymbol> findByBranchIdAndCode(String branchId, String code);
}
