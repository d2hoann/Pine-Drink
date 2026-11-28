package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.Topping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu topping. */
@Repository
public interface ToppingRepository extends JpaRepository<Topping, String> {
    /**
     * Kiểm tra sự tồn tại của topping theo mã.
     *
     * @param code mã
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByCode(String code);

    /**
     * Tìm topping theo trạng thái.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách topping thỏa các điều kiện yêu cầu
     */
    List<Topping> findByStatus(String status);
}
