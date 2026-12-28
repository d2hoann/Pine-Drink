package com.hoandev.pinedrink.repository;

import java.util.List;
import java.util.Collection;
import com.hoandev.pinedrink.entity.Payroll;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu bảng lương. */
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, String> {

    /**
     * Đọc bảng lương cùng các quan hệ cần thiết của kỳ công.
     *
     * @param periodId định danh kỳ chấm công
     * @return bảng lương tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            select p from Payroll p
            left join fetch p.confirmedByAccount
            where p.period.id = :periodId
            """)
    Optional<Payroll> findByPeriodWithDetails(String periodId);

    /**
     * Đọc bảng lương của nhiều kỳ công kèm người xác nhận.
     *
     * @param periodIds định danh các kỳ công
     * @return những bảng lương đã được lập
     */
    @Query("""
            select p from Payroll p
            left join fetch p.confirmedByAccount
            where p.period.id in :periodIds
            """)
    List<Payroll> findByPeriodIds(Collection<String> periodIds);

    /**
     * Đọc định danh chi nhánh từ bảng lương được chỉ định.
     *
     * @param id định danh bảng lương
     * @return bảng lương tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("select p.period.branch.id from Payroll p where p.id = :id")
    Optional<String> findBranchIdById(String id);

    /**
     * Đọc bảng lương theo định danh và khóa bản ghi trong giao dịch.
     *
     * @param id định danh bảng lương
     * @return bảng lương tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payroll p where p.id = :id")
    Optional<Payroll> findByIdForUpdate(String id);
}
