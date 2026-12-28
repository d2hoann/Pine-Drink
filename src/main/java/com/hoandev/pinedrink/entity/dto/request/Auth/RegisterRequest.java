package com.hoandev.pinedrink.entity.dto.request.Auth;

import com.hoandev.pinedrink.utils.Constants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Thông tin đăng ký tài khoản gửi cùng yêu cầu cấp mã OTP.
 */
@Getter
@Setter
public class RegisterRequest {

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

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(regexp = Constants.PHONE_PATTERN, message = Constants.PHONE_MESSAGE)
    private String phone;

    /** Mục đích : SiteKey dùng để: identify public site/channel
     */
    @NotBlank(message = "Site key is required")
    @Size(max = 100, message = "Site key must not exceed 100 characters")
    private String siteKey;

    /** Khởi tạo đối tượng với các giá trị được cung cấp. */
    public RegisterRequest() {
    }

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param username tên đăng nhập
     * @param password mật khẩu
     * @param fullName họ tên
     * @param email địa chỉ email của tài khoản
     * @param phone số điện thoại
     * @param siteKey khóa nhận diện cấu hình phía khách
     */
    public RegisterRequest(String username, String password, String fullName, String email, String phone, String siteKey) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.siteKey = siteKey;
    }

}
