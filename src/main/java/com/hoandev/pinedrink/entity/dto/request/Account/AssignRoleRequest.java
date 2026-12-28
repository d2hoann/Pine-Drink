package com.hoandev.pinedrink.entity.dto.request.Account;

import com.hoandev.pinedrink.utils.Constants;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Dữ liệu yêu cầu gán vai trò. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignRoleRequest {

    @NotBlank(message = "Role code is required")
    private String roleCode;

    @Builder.Default
    private String scopeType = Constants.SCOPE_SYSTEM;


    private String branchId;

    private LocalDateTime expiresAt;
}
