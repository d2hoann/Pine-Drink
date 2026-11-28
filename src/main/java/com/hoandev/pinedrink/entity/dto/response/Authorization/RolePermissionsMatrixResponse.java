package com.hoandev.pinedrink.entity.dto.response.Authorization;

import java.util.List;
import java.util.Map;

/**
 * Dữ liệu ma trận vai trò và quyền được trao đổi qua API.
 *
 * @param roles danh sách vai trò
 * @param permissions các mã quyền đang có hiệu lực
 * @param matrix ma trận quyền theo vai trò và phạm vi
 */
public record RolePermissionsMatrixResponse(
        List<RoleResponse> roles,
        List<PermissionResponse> permissions,
        Map<String, List<String>> matrix
) {
}
