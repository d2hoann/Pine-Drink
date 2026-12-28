package com.hoandev.pinedrink.entity.dto.request.Report;

/**
 * Bộ lọc báo cáo sản phẩm.
 *
 * @param categoryId danh mục cần xem, rỗng nghĩa là tất cả
 * @param status trạng thái sản phẩm, rỗng nghĩa là tất cả
 */
public record ProductReportRequest(String categoryId, String status) {
}
