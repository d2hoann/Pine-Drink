package com.hoandev.pinedrink.repository;

import java.util.Collection;
import com.hoandev.pinedrink.entity.BranchProductAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu tình trạng bán sản phẩm tại chi nhánh. */
@Repository
public interface BranchProductAvailabilityRepository extends JpaRepository<BranchProductAvailability, String> {
    /**
     * Tìm tình trạng bán sản phẩm tại chi nhánh theo định danh chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách tình trạng bán sản phẩm tại chi nhánh thỏa các điều kiện yêu cầu
     */
    List<BranchProductAvailability> findByBranchId(String branchId);

    /**
     * Tìm tình trạng bán sản phẩm tại chi nhánh theo định danh chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @param productStatus trạng thái sản phẩm
     * @param categoryStatus trạng thái danh mục sản phẩm
     * @return danh sách tình trạng bán sản phẩm tại chi nhánh thỏa các điều kiện yêu cầu
     */
    @Query("""
            SELECT a FROM BranchProductAvailability a
            WHERE a.branch.id = :branchId
              AND a.product.status = :productStatus
              AND a.product.category.status = :categoryStatus
            """)
    List<BranchProductAvailability> findPublicByBranchId(
            @Param("branchId") String branchId,
            @Param("productStatus") String productStatus,
            @Param("categoryStatus") String categoryStatus
    );

    /**
     * Tìm tình trạng bán sản phẩm tại chi nhánh theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh tình trạng bán sản phẩm tại chi nhánh
     * @param branchId định danh chi nhánh
     * @return tình trạng bán sản phẩm tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<BranchProductAvailability> findByIdAndBranchId(String id, String branchId);

    /**
     * Tìm tình trạng bán sản phẩm tại chi nhánh theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh tình trạng bán sản phẩm tại chi nhánh
     * @param branchId định danh chi nhánh
     * @param productStatus trạng thái sản phẩm
     * @param categoryStatus trạng thái danh mục sản phẩm
     * @return tình trạng bán sản phẩm tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    @Query("""
            SELECT a FROM BranchProductAvailability a
            WHERE a.id = :id
              AND a.branch.id = :branchId
              AND a.product.status = :productStatus
              AND a.product.category.status = :categoryStatus
            """)
    Optional<BranchProductAvailability> findPublicByIdAndBranchId(
            @Param("id") String id,
            @Param("branchId") String branchId,
            @Param("productStatus") String productStatus,
            @Param("categoryStatus") String categoryStatus
    );

    /**
     * Kiểm tra sự tồn tại của tình trạng bán sản phẩm tại chi nhánh theo định danh chi nhánh, định danh sản
     * phẩm.
     *
     * @param branchId định danh chi nhánh
     * @param productId định danh sản phẩm
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndProductId(String branchId, String productId);
    /**
     * Kiểm tra sự tồn tại của tình trạng bán sản phẩm tại chi nhánh theo định danh chi nhánh, định danh sản
     * phẩm, định danh bản ghi khác giá trị đã cho.
     *
     * @param branchId định danh chi nhánh
     * @param productId định danh sản phẩm
     * @param id định danh tình trạng bán sản phẩm tại chi nhánh
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndProductIdAndIdNot(String branchId, String productId, String id);

    /**
     * Tìm cấu hình bán của nhiều sản phẩm tại chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @param productIds các định danh sản phẩm
     * @return cấu hình bán tìm được
     */
    List<BranchProductAvailability> findByBranchIdAndProductIdIn(String branchId, Collection<String> productIds);
}
