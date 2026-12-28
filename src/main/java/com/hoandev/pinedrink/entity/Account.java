package com.hoandev.pinedrink.entity;

import java.time.temporal.ChronoUnit;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Dữ liệu lưu trữ cho tài khoản. */
@Getter
@Setter
@Entity
@Table(name = "ia_account")
public class Account extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "auth_provider", nullable = false)
    private String authProvider = "LOCAL";

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "has_local_password", nullable = false)
    private Boolean hasLocalPassword = true;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /** Token phát hành trước thời điểm này không còn hiệu lực. */
    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    /**
     * Đổi mật khẩu và làm mất hiệu lực các token đã phát hành.
     *
     * @param encodedPassword mật khẩu đã mã hóa
     */
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
        this.passwordChangedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
