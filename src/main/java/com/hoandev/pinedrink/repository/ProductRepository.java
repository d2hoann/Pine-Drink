package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import com.hoandev.pinedrink.repository.custom.ProductRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Truy vấn và lưu dữ liệu sản phẩm. */
@Repository
public interface ProductRepository extends JpaRepository<Product, String>, ProductRepositoryCustom {
    /**
     * Check if a product with the given code exists.
     *
     * @param code the code of the product
     * @return true if the product exists, false otherwise
     */
    boolean existsByCode(String code);

    /**
     * Tìm và phân trang sản phẩm theo từ khóa, danh mục và trạng thái.
     *
     * @param keyword từ khóa tìm kiếm
     * @param categoryId định danh danh mục sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param categoryStatus trạng thái danh mục sản phẩm
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu sản phẩm cùng thông tin phân trang
     */
    @Query("""
            SELECT p FROM Product p
            WHERE (:keyword IS NULL OR :keyword = '' OR 
                   LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR 
                   LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR :categoryId = '' OR p.category.id = :categoryId)
              AND (:status IS NULL OR :status = '' OR p.status = :status)
              AND (:categoryStatus IS NULL OR :categoryStatus = '' OR p.category.status = :categoryStatus)
            """)
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") String categoryId,
            @Param("status") String status,
            @Param("categoryStatus") String categoryStatus,
            Pageable pageable
    );

    /**
     * Tìm và phân trang thông tin rút gọn của sản phẩm theo bộ lọc.
     *
     * @param keyword từ khóa tìm kiếm
     * @param categoryId định danh danh mục sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu sản phẩm cùng thông tin phân trang
     */
    @Query("""
            SELECT new com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse(
                p.id,
                p.code,
                p.name,
                p.imageUrl,
                p.basePrice,
                p.preparationMinutes,
                p.isFeatured,
                p.isBestSeller,
                c.id,
                c.name,
                p.status
            )
            FROM Product p
            JOIN p.category c
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:categoryId IS NULL OR :categoryId = '' OR c.id = :categoryId)
              AND (:status IS NULL OR :status = '' OR p.status = :status)
            """)
    Page<ProductSummaryResponse> searchProductSummaries(
            @Param("keyword") String keyword,
            @Param("categoryId") String categoryId,
            @Param("status") String status,
            Pageable pageable
    );

    /**
     * Đổi trạng thái hàng loạt cho sản phẩm của danh mục khi khớp trạng thái nguồn.
     *
     * @param categoryId định danh danh mục sản phẩm
     * @param currentStatus trạng thái hiện tại
     * @param productStatus trạng thái sản phẩm
     * @return số dòng bị tác động
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Product p
            SET p.status = :productStatus
            WHERE p.category.id = :categoryId
              AND p.status = :currentStatus
            """)
    int updateStatusByCategoryIdAndStatus(
            @Param("categoryId") String categoryId,
            @Param("currentStatus") String currentStatus,
            @Param("productStatus") String productStatus
    );
}
