package com.hoandev.pinedrink.entity.dto.request.Account;

import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/** Dữ liệu yêu cầu tạo tài khoản. */
@Builder
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = Constants.USERNAME_PATTERN, message = Constants.USERNAME_MESSAGE)
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(
            regexp = Constants.PASSWORD_PATTERN,
            message = Constants.PASSWORD_MESSAGE
    )
    private String password;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
    private String fullName;

    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(regexp = Constants.PHONE_PATTERN, message = Constants.PHONE_MESSAGE)
    private String phone;

    private String avatarUrl;


    @Builder.Default
    private String status = Constants.STATUS_ACTIVE;

    @NotBlank(message = "Role code is required")
    private String roleCode;

    @Builder.Default
    private String scopeType = Constants.SCOPE_SYSTEM;


    private String scopeBranchId;

    private LocalDateTime expiresAt;
}
