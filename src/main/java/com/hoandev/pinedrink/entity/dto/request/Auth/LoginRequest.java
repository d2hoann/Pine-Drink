package com.hoandev.pinedrink.entity.dto.request.Auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Dữ liệu đầu vào cho thao tác đăng nhập. */
@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Username or email is required")
    @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;

    /** Khởi tạo đối tượng với các giá trị được cung cấp. */
    public LoginRequest() {
    }

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param username tên đăng nhập
     * @param password mật khẩu
     */
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
