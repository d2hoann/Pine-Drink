package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.PickupTimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu khung giờ nhận hàng tại quầy. */
@Repository
public interface PickupTimeSlotRepository extends JpaRepository<PickupTimeSlot, String> {
    /**
     * Tìm khung giờ nhận hàng tại quầy theo định danh chi nhánh, trạng thái.
     *
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return danh sách khung giờ nhận hàng tại quầy thỏa các điều kiện yêu cầu
     */
    List<PickupTimeSlot> findByBranchIdAndStatus(String branchId, String status);
}
