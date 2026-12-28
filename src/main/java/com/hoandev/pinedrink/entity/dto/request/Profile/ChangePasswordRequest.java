package com.hoandev.pinedrink.entity.dto.request.Profile;

import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for changing password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters")
    @Pattern(
            regexp = Constants.PASSWORD_PATTERN,
            message = Constants.NEW_PASSWORD_MESSAGE
    )
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    /** Refresh token của thiết bị đang dùng, để thiết bị này không bị đăng xuất. */
    private String refreshToken;
}
