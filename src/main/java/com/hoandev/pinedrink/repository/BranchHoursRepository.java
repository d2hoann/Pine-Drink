package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.BranchHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu lịch mở cửa của chi nhánh. */
@Repository
public interface BranchHoursRepository extends JpaRepository<BranchHours, String> {

    /**
     * Tìm lịch mở cửa của chi nhánh theo định danh chi nhánh, ngày trong tuần.
     *
     * @param branchId định danh chi nhánh
     * @param dayOfWeek ngày trong tuần
     * @return lịch mở cửa của chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<BranchHours> findByBranchIdAndDayOfWeek(String branchId, int dayOfWeek);

    /**
     * Tìm lịch mở cửa của chi nhánh theo định danh chi nhánh.
     *
     * @param branchId định danh chi nhánh
     * @return danh sách lịch mở cửa của chi nhánh thỏa các điều kiện yêu cầu
     */
    List<BranchHours> findByBranchId(String branchId);

    /**
     * Tìm lịch mở cửa của chi nhánh theo định danh chi nhánh nằm trong danh sách.
     *
     * @param branchIds danh sách định danh chi nhánh
     * @return danh sách lịch mở cửa của chi nhánh thỏa các điều kiện yêu cầu
     */
    List<BranchHours> findByBranchIdIn(Collection<String> branchIds);

    /**
     * Tìm lịch mở cửa của chi nhánh theo định danh bản ghi, định danh chi nhánh.
     *
     * @param id định danh lịch mở cửa của chi nhánh
     * @param branchId định danh chi nhánh
     * @return lịch mở cửa của chi nhánh tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<BranchHours> findByIdAndBranchId(String id, String branchId);

    /**
     * Kiểm tra sự tồn tại của lịch mở cửa của chi nhánh theo định danh chi nhánh, ngày trong tuần.
     *
     * @param branchId định danh chi nhánh
     * @param dayOfWeek ngày trong tuần
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndDayOfWeek(String branchId, int dayOfWeek);

    /**
     * Kiểm tra sự tồn tại của lịch mở cửa của chi nhánh theo định danh chi nhánh, ngày trong tuần, định danh
     * bản ghi khác giá trị đã cho.
     *
     * @param branchId định danh chi nhánh
     * @param dayOfWeek ngày trong tuần
     * @param id định danh lịch mở cửa của chi nhánh
     * @return {@code true} nếu có bản ghi thỏa điều kiện
     */
    boolean existsByBranchIdAndDayOfWeekAndIdNot(String branchId, int dayOfWeek, String id);
}
