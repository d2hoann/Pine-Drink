package com.hoandev.pinedrink.repository;

import org.springframework.data.jpa.repository.Modifying;
import com.hoandev.pinedrink.entity.Voucher;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu mã ưu đãi. */
@Repository
public interface VoucherRepository extends JpaRepository<Voucher, String> {

    /**
     * Kiểm tra sự tồn tại của mã ưu đãi theo mã.
     *
     * @param code mã
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByCode(String code);

    /**
     * Kiểm tra sự tồn tại của mã ưu đãi theo mã, định danh bản ghi khác giá trị đã cho.
     *
     * @param code mã
     * @param id định danh mã ưu đãi
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByCodeAndIdNot(String code, String id);

    /**
     * Đọc mã ưu đãi theo mã và khóa bản ghi trong giao dịch.
     *
     * @param code mã
     * @return mã ưu đãi tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Voucher v WHERE v.code = :code")
    Optional<Voucher> findByCodeForUpdate(@Param("code") String code);

    /**
     * Tìm mã ưu đãi theo các điều kiện lọc được cung cấp.
     *
     * @param keyword từ khóa tìm kiếm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param discountType kiểu tính giảm giá
     * @param branchId định danh chi nhánh
     * @param activeAt thời điểm dùng để lọc dữ liệu còn hiệu lực
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu mã ưu đãi cùng thông tin phân trang
     */
    @Query("""
            select v from Voucher v
            where (:keyword is null
                    or lower(v.code) like lower(concat('%', :keyword, '%'))
                    or lower(v.name) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(v.description, '')) like lower(concat('%', :keyword, '%')))
              and (:status is null or v.status = :status)
              and (:discountType is null or v.discountType = :discountType)
              and (:activeAt is null or (v.startAt <= :activeAt and v.endAt >= :activeAt))
              and (:branchId is null
                    or exists (select 1 from VoucherBranch vb
                               where vb.voucher.id = v.id and vb.branch.id = :branchId)
                    or not exists (select 1 from VoucherBranch vb2 where vb2.voucher.id = v.id))
            """)
    Page<Voucher> search(@Param("keyword") String keyword,
                         @Param("status") String status,
                         @Param("discountType") String discountType,
                         @Param("branchId") String branchId,
                         @Param("activeAt") java.time.LocalDateTime activeAt,
                         Pageable pageable);

    /**
     * Trả lại một lượt dùng voucher.
     *
     * @param voucherId định danh voucher
     */
    @Modifying
    @Query("UPDATE Voucher v SET v.usedCount = v.usedCount - 1 WHERE v.id = :voucherId AND v.usedCount > 0")
    void decreaseUsedCount(@Param("voucherId") String voucherId);
}
