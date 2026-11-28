package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu danh mục sản phẩm. */
@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
    /**
     * Kiểm tra sự tồn tại của danh mục sản phẩm theo mã.
     *
     * @param code mã
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByCode(String code);

    /**
     * Tìm danh mục sản phẩm theo trạng thái và sắp xếp theo Display đơn hàng.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách danh mục sản phẩm thỏa các điều kiện yêu cầu
     */
    List<Category> findByStatusOrderByDisplayOrder(String status);

    /**
     * Tìm danh mục sản phẩm theo trạng thái.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu danh mục sản phẩm cùng thông tin phân trang
     */
    Page<Category> findByStatus(String status, Pageable pageable);
}
