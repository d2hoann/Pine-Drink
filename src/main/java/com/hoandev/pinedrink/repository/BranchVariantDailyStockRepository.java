package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.BranchVariantDailyStock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu hạn mức bán theo ngày của biến thể tại chi nhánh. */
@Repository
public interface BranchVariantDailyStockRepository extends JpaRepository<BranchVariantDailyStock, String> {
    /**
     * Tìm hạn mức bán theo ngày của biến thể tại chi nhánh theo định danh chi nhánh, định danh biến thể, ngày
     * áp dụng hạn mức.
     *
     * @param branchId định danh chi nhánh
     * @param variantId định danh biến thể sản phẩm
     * @param stockDate ngày áp dụng hạn mức
     * @return hạn mức bán theo ngày của biến thể tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù
     *   hợp
     */
    Optional<BranchVariantDailyStock> findByBranchIdAndVariantIdAndStockDate(String branchId, String variantId, LocalDate stockDate);
    /**
     * Tìm hạn mức bán theo ngày của biến thể tại chi nhánh theo định danh chi nhánh, ngày áp dụng hạn mức.
     *
     * @param branchId định danh chi nhánh
     * @param stockDate ngày áp dụng hạn mức
     * @return danh sách hạn mức bán theo ngày của biến thể tại chi nhánh thỏa các điều kiện yêu cầu
     */
    List<BranchVariantDailyStock> findByBranchIdAndStockDate(String branchId, LocalDate stockDate);

    /**
     * Đọc hạn mức bán theo ngày của biến thể tại chi nhánh theo định danh và khóa bản ghi trong giao dịch.
     *
     * @param id định danh hạn mức bán theo ngày của biến thể tại chi nhánh
     * @return hạn mức bán theo ngày của biến thể tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù
     *   hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from BranchVariantDailyStock s where s.id = :id")
    Optional<BranchVariantDailyStock> findByIdForUpdate(@Param("id") String id);

    /**
     * Đọc và khóa hạn mức theo chi nhánh, biến thể và ngày trong giao dịch.
     *
     * @param branchId định danh chi nhánh
     * @param variantId định danh biến thể sản phẩm
     * @param stockDate ngày áp dụng hạn mức
     * @return hạn mức bán theo ngày của biến thể tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù
     *   hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select s from BranchVariantDailyStock s
            where s.branch.id = :branchId
              and s.variant.id = :variantId
              and s.stockDate = :stockDate
            """)
    Optional<BranchVariantDailyStock> findForUpdate(
            @Param("branchId") String branchId,
            @Param("variantId") String variantId,
            @Param("stockDate") LocalDate stockDate);
}
