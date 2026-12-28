package com.hoandev.pinedrink.entity.dto.request.Attendance;

import com.hoandev.pinedrink.entity.enums.PeriodListType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Điều kiện đọc danh sách bảng theo tháng.
 *
 * @param type loại danh sách, mặc định là bảng chấm công
 * @param branchId chi nhánh cần xem, rỗng nghĩa là mọi chi nhánh được phân quyền
 * @param from tháng đầu dạng {@code yyyy-MM}, rỗng nghĩa là không giới hạn
 * @param to tháng cuối dạng {@code yyyy-MM}, rỗng nghĩa là không giới hạn
 * @param status trạng thái ứng với loại danh sách, rỗng nghĩa là tất cả
 * @param page chỉ số trang, bắt đầu từ 0
 * @param size số dòng mỗi trang
 */
public record PeriodListRequest(
        PeriodListType type, String branchId, String from, String to, String status,
        @Min(0) Integer page, @Min(1) @Max(100) Integer size) {

    public PeriodListRequest {
        type = type == null ? PeriodListType.ATTENDANCE : type;
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
