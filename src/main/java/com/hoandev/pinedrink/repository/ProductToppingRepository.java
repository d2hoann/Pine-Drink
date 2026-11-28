package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.ProductTopping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu topping áp dụng cho sản phẩm. */
@Repository
public interface ProductToppingRepository extends JpaRepository<ProductTopping, String> {
    /**
     * Kiểm tra sự tồn tại của topping áp dụng cho sản phẩm theo định danh sản phẩm, định danh topping.
     *
     * @param productId định danh sản phẩm
     * @param toppingId định danh topping
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByProductIdAndToppingId(String productId, String toppingId);

    /**
     * Tìm topping áp dụng cho sản phẩm theo định danh sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @return danh sách topping áp dụng cho sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductTopping> findByProductId(String productId);

    /**
     * Tìm topping áp dụng cho sản phẩm theo định danh sản phẩm, trạng thái.
     *
     * @param productId định danh sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách topping áp dụng cho sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductTopping> findByProductIdAndStatus(String productId, String status);
}
