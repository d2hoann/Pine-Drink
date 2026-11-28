package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.entity.AccountRoleAssignment;
import com.hoandev.pinedrink.entity.CustomerProfile;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountDetailResponse;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountListItemResponse;
import com.hoandev.pinedrink.entity.dto.response.Account.AccountRoleAssignmentResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/** Ánh xạ quản trị tài khoản giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class AccountManagementMapper {

    /**
     * Ánh xạ thông tin tóm tắt quản trị tài khoản để hiển thị trong danh sách.
     *
     * @param account tài khoản
     * @param roles danh sách vai trò
     * @return thông tin tài khoản cho một dòng trong danh sách quản trị
     */
    public AccountListItemResponse toListItem(Account account, List<String> roles) {
        return AccountListItemResponse.builder()
                .id(account.getId())
                .username(account.getUsername())
                .fullName(account.getFullName())
                .email(account.getEmail())
                .phone(account.getPhone())
                .avatarUrl(account.getAvatarUrl())
                .status(account.getStatus())
                .lastLoginAt(account.getLastLoginAt())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .roles(roles)
                .build();
    }

    /**
     * Chuyển giá trị sang kiểu Detail.
     *
     * @param account tài khoản
     * @param customerProfile hồ sơ khách hàng
     * @param roleAssignments danh sách vai trò đã gán
     * @return giá trị sang kiểu Detail
     */
    public AccountDetailResponse toDetail(Account account,
                                          CustomerProfile customerProfile,
                                          List<AccountRoleAssignmentResponse> roleAssignments) {
        return AccountDetailResponse.builder()
                .id(account.getId())
                .username(account.getUsername())
                .fullName(account.getFullName())
                .email(account.getEmail())
                .phone(account.getPhone())
                .avatarUrl(account.getAvatarUrl())
                .status(account.getStatus())
                .lastLoginAt(account.getLastLoginAt())
                .dateOfBirth(customerProfile != null ? customerProfile.getDateOfBirth() : null)
                .gender(customerProfile != null ? customerProfile.getGender() : null)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .roleAssignments(roleAssignments)
                .build();
    }

    /**
     * Ánh xạ dữ liệu gán vai trò cho tài khoản sang cấu trúc phản hồi của API.
     *
     * @param assignment bản ghi gán vai trò
     * @return gán vai trò cho tài khoản sau khi xử lý
     */
    public AccountRoleAssignmentResponse toRoleAssignmentResponse(AccountRoleAssignment assignment) {
        return AccountRoleAssignmentResponse.builder()
                .assignmentId(assignment.getId())
                .roleId(assignment.getRole().getId())
                .roleCode(assignment.getRole().getCode())
                .roleName(assignment.getRole().getName())
                .scopeId(assignment.getScope().getId())
                .scopeType(assignment.getScope().getScopeType())
                .scopeBranchId(assignment.getScope().getBranch() != null ? assignment.getScope().getBranch().getId() : null)
                .status(assignment.getStatus())
                .assignedAt(assignment.getAssignedAt())
                .expiresAt(assignment.getExpiresAt())
                .build();
    }
}
