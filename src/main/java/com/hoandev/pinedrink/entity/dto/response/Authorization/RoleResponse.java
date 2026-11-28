package com.hoandev.pinedrink.entity.dto.response.Authorization;

/**
 * Dữ liệu vai trò được trao đổi qua API.
 *
 * @param code mã
 * @param name tên
 * @param description nội dung mô tả
 * @param roleType vai trò loại
 * @param status mã trạng thái cần lọc hoặc áp dụng
 * @param editable cờ cho biết mục có thể chỉnh sửa
 */
public record RoleResponse(
        String code,
        String name,
        String description,
        String roleType,
        String status,
        boolean editable
) {
}
