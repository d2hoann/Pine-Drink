package com.hoandev.pinedrink.entity.dto.request.Auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Yêu cầu cấp token truy cập mới bằng token làm mới. */
public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token is required")
    @Size(min = 10, max = 500, message = "Refresh token must be between 10 and 500 characters")
    private String refreshToken;

    /** Khởi tạo đối tượng với các giá trị được cung cấp. */
    public RefreshTokenRequest() {
    }

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param refreshToken token làm mới
     */
    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    /**
     * Trả về token làm mới.
     *
     * @return token làm mới
     */
    public String getRefreshToken() {
        return refreshToken;
    }

    /**
     * Đặt token làm mới.
     *
     * @param refreshToken token làm mới
     */
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
