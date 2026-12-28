package com.hoandev.pinedrink.entity.dto.request.Account;

import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Dữ liệu yêu cầu đặt lại mật khẩu. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminResetPasswordRequest {

    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters")
    @Pattern(
            regexp = Constants.PASSWORD_PATTERN,
            message = Constants.NEW_PASSWORD_MESSAGE
    )
    private String newPassword;
}
