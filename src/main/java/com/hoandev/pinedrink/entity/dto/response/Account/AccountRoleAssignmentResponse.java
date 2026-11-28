package com.hoandev.pinedrink.entity.dto.response.Account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Dữ liệu gán vai trò cho tài khoản được trao đổi qua API. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRoleAssignmentResponse {
    private String assignmentId;
    private String roleId;
    private String roleCode;
    private String roleName;
    private String scopeId;
    private String scopeType;
    private String scopeBranchId;
    private String status;
    private LocalDateTime assignedAt;
    private LocalDateTime expiresAt;
}
