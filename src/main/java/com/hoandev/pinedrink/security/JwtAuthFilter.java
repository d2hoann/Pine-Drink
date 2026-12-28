package com.hoandev.pinedrink.security;

import com.hoandev.pinedrink.entity.Account;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.utils.Constants;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filter xác thực JWT cho mỗi request.
 *
 * <p>Đọc Bearer token từ header Authorization, kiểm tra token, lấy thông tin
 * người dùng, rồi lưu Authentication vào SecurityContext để Spring Security
 * xử lý phân quyền ở các bước sau.</p>
 */
@Component
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String RESET_PASSWORD_PATH = "/api/v1/auth/reset-password";

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;
    private final ObjectMapper objectMapper;

    /**
     * Khởi tạo thành phần xử lý JWT xác thực Filter với các phụ thuộc cần dùng.
     *
     * @param jwtTokenProvider JWT token nhà cung cấp
     * @param customUserDetailsService dịch vụ Custom thông tin người dùng và quyền được sử dụng
     * @param objectMapper bộ ánh xạ dữ liệu Object
     */
    public JwtAuthFilter(JwtTokenProvider jwtTokenProvider, CustomUserDetailsService customUserDetailsService, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.customUserDetailsService = customUserDetailsService;
        this.objectMapper = objectMapper;
    }

    /**
     * Xác thực request hiện tại bằng JWT trước khi chuyển tiếp filter chain.
     *
     * @param request yêu cầu HTTP đang được xử lý
     * @param response phản hồi HTTP cần ghi
     * @param filterChain chuỗi bộ lọc còn lại
     * @throws ServletException nếu chuỗi xử lý HTTP phát sinh lỗi
     * @throws IOException nếu thao tác đọc hoặc ghi gặp lỗi I/O
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            authenticateRequest(request, response);

            if (response.isCommitted()) {
                return;
            }
        } catch (Exception exception) {
            log.error(
                    "Cannot authenticate request {}: {}",
                    request.getRequestURI(),
                    exception.getMessage(),
                    exception
            );
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Trích xuất token, kiểm tra hợp lệ, tạo principal, rồi set authentication.
     *
     * @param request yêu cầu HTTP đang được xử lý
     * @param response phản hồi HTTP cần ghi
     * @throws IOException nếu thao tác đọc hoặc ghi gặp lỗi I/O
     */
    private void authenticateRequest(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        String token = extractToken(request);

        if (token == null) {
            return;
        }

        if (!jwtTokenProvider.validateToken(token)) {
            log.warn("Invalid token for request: {}", request.getRequestURI());
            return;
        }

        Claims claims = jwtTokenProvider.parseToken(token);
        // Token đặt lại mật khẩu chỉ dùng cho đúng API đó, và API đó không nhận token đăng nhập.
        if (jwtTokenProvider.isResetToken(claims) != isResetPasswordRequest(request)) {
            log.warn("Token type is not accepted for request: {}", request.getRequestURI());
            return;
        }

        Account account = customUserDetailsService.loadAccountById(claims.getSubject());
        if (jwtTokenProvider.isIssuedBefore(claims, account.getPasswordChangedAt())) {
            log.warn("Token was issued before the last password change: accountId={}", account.getId());
            return;
        }

        UserPrincipal userPrincipal = createUserPrincipal(claims, account);

        if (!userPrincipal.isEnabled()) {
            rejectDisabledAccount(userPrincipal, response);
            return;
        }

        setAuthentication(userPrincipal, request);
    }

    /**
     * Kiểm tra yêu cầu có phải là đặt lại mật khẩu hay không.
     *
     * @param request yêu cầu HTTP hiện tại
     * @return {@code true} nếu là API đặt lại mật khẩu
     */
    private boolean isResetPasswordRequest(HttpServletRequest request) {
        return RESET_PASSWORD_PATH.equals(request.getRequestURI().substring(request.getContextPath().length()));
    }

    /**
     * Tạo UserPrincipal theo loại token: reset token hoặc access token.
     *
     * @param claims các thuộc tính đã trích xuất từ JWT
     * @param account tài khoản sở hữu token
     * @return danh tính được nạp theo loại token và các thuộc tính đi kèm
     */
    private UserPrincipal createUserPrincipal(Claims claims, Account account) {
        return jwtTokenProvider.isResetToken(claims)
                ? customUserDetailsService.buildPrincipal(account)
                : customUserDetailsService.buildPrincipal(account, extractRoles(claims));
    }

    /**
     * Lấy danh sách role từ claims của access token.
     *
     * @param claims các thuộc tính đã trích xuất từ JWT
     * @return danh sách mã vai trò trong token
     */
    private List<String> extractRoles(Claims claims) {
        Object rolesClaim = claims.get("roles");

        if (!(rolesClaim instanceof List<?> roles) || roles.isEmpty()) {
            throw new IllegalStateException(
                    "Access token does not contain roles claim"
            );
        }

        return roles.stream()
                .map(String::valueOf)
                .toList();
    }

    /**
     * Tạo Authentication và lưu vào SecurityContext của request hiện tại.
     *
     * @param userPrincipal danh tính người dùng đã tạo từ token
     * @param request yêu cầu HTTP đang được xử lý
     */
    private void setAuthentication(
            UserPrincipal userPrincipal,
            HttpServletRequest request
    ) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userPrincipal, // thông tin của user
                        null,
                        userPrincipal.getAuthorities() // ds quyền
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        log.debug(
                "Authentication set for user: {}",
                userPrincipal.getUsername()
        );
    }

    /**
     * Từ chối request khi tài khoản trong token đã bị vô hiệu hóa.
     *
     * @param userPrincipal danh tính người dùng đã tạo từ token
     * @param response phản hồi HTTP cần ghi
     * @throws IOException nếu thao tác đọc hoặc ghi gặp lỗi I/O
     */
    private void rejectDisabledAccount(
            UserPrincipal userPrincipal,
            HttpServletResponse response
    ) throws IOException {

        log.warn(
                "Rejected token for disabled account: accountId={}, status={}",
                userPrincipal.getId(),
                userPrincipal.getStatus()
        );

        writeAuthError(
                response,
                ErrorCode.AUTH_006,
                HttpServletResponse.SC_FORBIDDEN
        );
    }

    /**
     * Lấy JWT từ header Authorization theo định dạng Bearer token.
     *
     * @param request yêu cầu HTTP đang được xử lý
     * @return JWT từ header xác thực, hoặc {@code null} khi không có token
     */
    private String extractToken(HttpServletRequest request) {
        String authorizationHeader =
                request.getHeader(AUTHORIZATION_HEADER);

        if (!StringUtils.hasText(authorizationHeader)
                || !authorizationHeader.startsWith(Constants.BEARER_PREFIX)) {
            return null;
        }

        return authorizationHeader.substring(Constants.BEARER_PREFIX.length());
    }

    /**
     * Ghi response lỗi xác thực dạng JSON.
     *
     * @param response phản hồi HTTP cần ghi
     * @param errorCode mã lỗi nghiệp vụ
     * @param status trạng thái cần lọc hoặc mã HTTP cần trả về
     * @throws IOException nếu thao tác đọc hoặc ghi gặp lỗi I/O
     */
    private void writeAuthError(
            HttpServletResponse response,
            ErrorCode errorCode,
            int status
    ) throws IOException {

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        BaseResponse<?> errorResponse = BaseResponse.error(
                errorCode.getCode(),
                errorCode.getMessage()
        );

        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
