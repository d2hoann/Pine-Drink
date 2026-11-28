package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/** Truy vấn và lưu dữ liệu chi nhánh. */
@Repository
public interface BranchRepository extends JpaRepository<Branch, String> {
    /**
     * Tìm chi nhánh theo trạng thái.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu chi nhánh cùng thông tin phân trang
     */
    Page<Branch> findByStatus(String status, Pageable pageable);

    /**
     * Tìm chi nhánh theo trạng thái và sắp xếp theo thời điểm tạo.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách chi nhánh thỏa các điều kiện yêu cầu
     */
    List<Branch> findByStatusOrderByCreatedAtDesc(String status);

    /**
     * Tìm chi nhánh theo định danh bản ghi nằm trong danh sách.
     *
     * @param ids danh sách định danh
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu chi nhánh cùng thông tin phân trang
     */
    Page<Branch> findByIdIn(Set<String> ids, Pageable pageable);

    /**
     * Tìm chi nhánh theo định danh bản ghi nằm trong danh sách và sắp xếp theo tên, định danh bản ghi.
     *
     * @param ids danh sách định danh
     * @return danh sách chi nhánh thỏa các điều kiện yêu cầu
     */
    List<Branch> findByIdInOrderByNameAscIdAsc(Set<String> ids);

    /**
     * Tìm chi nhánh theo danh sách định danh.
     *
     * @param ids danh sách định danh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách chi nhánh thỏa các điều kiện yêu cầu
     */
    @Query("""
            SELECT b
            FROM Branch b
            WHERE b.id IN :ids
              AND b.status = :status
            ORDER BY b.createdAt DESC
            """)
    List<Branch> findActiveBranchesByIds(@Param("ids") Set<String> ids, @Param("status") String status);

    /**
     * Tìm chi nhánh theo định danh bản ghi nằm trong danh sách, trạng thái.
     *
     * @param ids danh sách định danh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu chi nhánh cùng thông tin phân trang
     */
    Page<Branch> findByIdInAndStatus(Set<String> ids, String status, Pageable pageable);

    /**
     * Kiểm tra sự tồn tại của chi nhánh theo mã.
     *
     * @param code mã
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByCode(String code);
}
