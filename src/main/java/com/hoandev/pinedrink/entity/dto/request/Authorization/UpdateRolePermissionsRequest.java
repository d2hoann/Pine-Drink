package com.hoandev.pinedrink.entity.dto.request.Authorization;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Dữ liệu yêu cầu cập nhật quyền của vai trò.
 *
 * @param permissions các mã quyền đang có hiệu lực
 */
public record UpdateRolePermissionsRequest(
        @NotNull List<String> permissions
) {
}
