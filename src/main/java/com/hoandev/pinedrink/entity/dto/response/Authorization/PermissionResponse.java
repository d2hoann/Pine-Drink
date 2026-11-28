package com.hoandev.pinedrink.entity.dto.response.Authorization;

/**
 * Dữ liệu quyền thao tác được trao đổi qua API.
 *
 * @param code mã
 * @param name tên
 * @param module mô-đun nghiệp vụ liên quan
 * @param description nội dung mô tả
 * @param status mã trạng thái cần lọc hoặc áp dụng
 */
public record PermissionResponse(
        String code,
        String name,
        String module,
        String description,
        String status
) {
}
