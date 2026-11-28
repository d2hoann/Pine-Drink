package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu biến thể sản phẩm. */
@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {
    /**
     * Kiểm tra sự tồn tại của biến thể sản phẩm theo định danh sản phẩm, mã biến thể.
     *
     * @param productId định danh sản phẩm
     * @param variantCode mã biến thể
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByProductIdAndVariantCode(String productId, String variantCode);

    /**
     * Tìm biến thể sản phẩm theo định danh sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu biến thể sản phẩm cùng thông tin phân trang
     */
    Page<ProductVariant> findByProductId(String productId, Pageable pageable);

    /**
     * Find product variants by product ID and status, ordered by display order.
     * Use Join Fetch to fetch the associated product entity to avoid N+1 query problem.
     *
     * @param productId the ID of the product
     * @param status    the status of the product variant
     * @return a list of product variants
     */
    @Query("SELECT pv FROM ProductVariant pv JOIN FETCH pv.product p " +
            "WHERE p.id = :productId AND pv.status = :status " +
            "ORDER BY pv.displayOrder ASC")
    List<ProductVariant> findByProductIdAndStatusOrderByDisplayOrder(
            @Param("productId") String productId,
            @Param("status") String status);

    /**
     * Lấy thông tin biến thể đang hoạt động của các sản phẩm được chọn.
     *
     * @param variantStatus trạng thái biến thể
     * @param productStatuses các trạng thái sản phẩm dùng để lọc
     * @return danh sách biến thể sản phẩm thỏa các điều kiện yêu cầu
     */
    @Query("SELECT pv FROM ProductVariant pv JOIN FETCH pv.product p " +
            "WHERE pv.status = :variantStatus AND p.status IN :productStatuses " +
            "ORDER BY p.name ASC, pv.displayOrder ASC")
    List<ProductVariant> findActiveVariantsForProducts(
            @Param("variantStatus") String variantStatus,
            @Param("productStatuses") List<String> productStatuses);
}
