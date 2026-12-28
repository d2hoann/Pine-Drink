package com.hoandev.pinedrink.security;

import java.util.UUID;
import java.time.LocalDateTime;
import java.time.ZoneId;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;

/**
 * Component responsible for generating and validating JWT tokens.
 */
@Component
public class JwtTokenProvider {

    private static final String TYPE_CLAIM = "type";
    private static final String RESET_TYPE = "reset";
    private final SecretKey key;
    private final long accessTokenExpirationSeconds;
    private final long refreshTokenExpirationSeconds;
    private final long resetTokenExpirationSeconds;

    /**
     * Khởi tạo thành phần xử lý JWT token nhà cung cấp với các phụ thuộc cần dùng.
     *
     * @param secret khóa bí mật dùng để tính chữ ký
     * @param accessTokenExpirationSeconds thời hạn token truy cập tính theo giây
     * @param refreshTokenExpirationSeconds thời hạn token làm mới tính theo giây
     * @param resetTokenExpirationSeconds thời hạn token đặt lại mật khẩu tính theo giây
     */
    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration}") long accessTokenExpirationSeconds,
            @Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpirationSeconds,
            @Value("${app.jwt.reset-token-expiration}") long resetTokenExpirationSeconds
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
        this.resetTokenExpirationSeconds = resetTokenExpirationSeconds;
    }

    /**
     * Generates an access token for the given user principal.
     *
     * @param principal the authenticated user's principal
     * @return a signed JWT access token
     */
    public String generateAccessToken(UserPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenExpirationSeconds * 1000);
        List<String> roles = principal.getRoleAuthorities();

        return Jwts.builder()
                .subject(principal.getId())
                .claim("username", principal.getUsername())
                .claim("email", principal.getEmail())
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * Generates a refresh token without user-specific claims.
     *
     * @return a signed JWT refresh token
     */
    public String generateRefreshToken() {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenExpirationSeconds * 1000);

        return Jwts.builder()
                .subject("refresh")
                // Hai lần đăng nhập trong cùng một giây vẫn phải nhận token khác nhau.
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * Generates a reset token for password reset flow.
     * Contains userId and a special claim to identify it as a reset token.
     *
     * @param userId the user ID
     * @return a signed JWT reset token
     */
    public String generateResetToken(String userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + resetTokenExpirationSeconds * 1000);

        return Jwts.builder()
                .subject(userId)
                .claim(TYPE_CLAIM, RESET_TYPE)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * Cho biết token chỉ dùng để đặt lại mật khẩu.
     *
     * @param claims nội dung token đã xác thực chữ ký
     * @return {@code true} nếu là token đặt lại mật khẩu
     */
    public boolean isResetToken(Claims claims) {
        return RESET_TYPE.equals(claims.get(TYPE_CLAIM, String.class));
    }

    /**
     * Cho biết token được phát hành trước lần đổi mật khẩu gần nhất.
     *
     * @param claims nội dung token đã xác thực chữ ký
     * @param passwordChangedAt thời điểm đổi mật khẩu, rỗng nếu chưa đổi
     * @return {@code true} nếu token không còn hiệu lực
     */
    public boolean isIssuedBefore(Claims claims, LocalDateTime passwordChangedAt) {
        return passwordChangedAt != null && claims.getIssuedAt().toInstant()
                .isBefore(passwordChangedAt.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Parses and verifies a JWT token, returning its claims.
     *
     * @param token the JWT token to parse
     * @return the claims extracted from the token
     * @throws JwtException if the token is invalid or expired
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates whether the given token is structurally and cryptographically valid.
     *
     * @param token the JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Returns the access token expiration duration in seconds.
     *
     * @return expiration time in seconds
     */
    public long getAccessTokenExpiresInSeconds() {
        return accessTokenExpirationSeconds;
    }

    /**
     * Returns the reset token expiration duration in seconds.
     *
     * @return expiration time in seconds
     */
    public long getResetTokenExpiresInSeconds() {
        return resetTokenExpirationSeconds;
    }
}
