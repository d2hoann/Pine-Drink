package com.hoandev.pinedrink.repository;

import java.util.Collection;
import com.hoandev.pinedrink.entity.BranchToppingAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu tình trạng bán topping tại chi nhánh. */
@Repository
public interface BranchToppingAvailabilityRepository extends JpaRepository<BranchToppingAvailability, String> {
    /**
     * Tìm tình trạng bán topping tại chi nhánh theo định danh chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách tình trạng bán topping tại chi nhánh thỏa các điều kiện yêu cầu
     */
    List<BranchToppingAvailability> findByBranchId(String branchId);
    /**
     * Tìm tình trạng bán topping tại chi nhánh theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh tình trạng bán topping tại chi nhánh
     * @param branchId định danh chi nhánh
     * @return tình trạng bán topping tại chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<BranchToppingAvailability> findByIdAndBranchId(String id, String branchId);
    /**
     * Kiểm tra sự tồn tại của tình trạng bán topping tại chi nhánh theo định danh chi nhánh, định danh topping.
     *
     * @param branchId định danh chi nhánh
     * @param toppingId định danh topping
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndToppingId(String branchId, String toppingId);
    /**
     * Kiểm tra sự tồn tại của tình trạng bán topping tại chi nhánh theo định danh chi nhánh, định danh topping,
     * định danh bản ghi khác giá trị đã cho.
     *
     * @param branchId định danh chi nhánh
     * @param toppingId định danh topping
     * @param id định danh tình trạng bán topping tại chi nhánh
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndToppingIdAndIdNot(String branchId, String toppingId, String id);

    /**
     * Tìm cấu hình bán của nhiều topping tại chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @param toppingIds các định danh topping
     * @return cấu hình bán tìm được
     */
    List<BranchToppingAvailability> findByBranchIdAndToppingIdIn(String branchId, Collection<String> toppingIds);
}
