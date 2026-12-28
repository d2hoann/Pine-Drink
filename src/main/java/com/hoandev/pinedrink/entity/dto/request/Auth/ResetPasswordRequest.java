package com.hoandev.pinedrink.entity.dto.request.Auth;

import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for resetting password.
 * Requires authentication via reset token (Bearer token).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(
            regexp = Constants.PASSWORD_PATTERN,
            message = Constants.PASSWORD_MESSAGE
    )
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

}
