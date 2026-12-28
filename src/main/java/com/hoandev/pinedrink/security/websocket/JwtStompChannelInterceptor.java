package com.hoandev.pinedrink.security.websocket;

import com.hoandev.pinedrink.entity.Account;
import com.hoandev.pinedrink.security.CustomUserDetailsService;
import com.hoandev.pinedrink.security.JwtTokenProvider;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.utils.Constants;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

/** Xác thực phiên STOMP và chuyển kiểm tra đăng ký kênh cho bộ bảo vệ. */
@Component
@Slf4j
public class JwtStompChannelInterceptor implements ChannelInterceptor {

    private static final String APPLICATION_PREFIX = "/app/";

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final StompSubscribeGuard subscribeGuard;

    /**
     * Khởi tạo thành phần xử lý JWT kết nối STOMP Channel Interceptor với các phụ thuộc cần dùng.
     *
     * @param jwtTokenProvider JWT token nhà cung cấp
     * @param userDetailsService dịch vụ Custom thông tin người dùng và quyền được sử dụng
     * @param subscribeGuard bộ kiểm tra quyền đăng ký đích STOMP
     */
    public JwtStompChannelInterceptor(JwtTokenProvider jwtTokenProvider, CustomUserDetailsService userDetailsService, StompSubscribeGuard subscribeGuard) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.subscribeGuard = subscribeGuard;
    }

    /** {@inheritDoc} */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand()) || StompCommand.STOMP.equals(accessor.getCommand())) {
            authenticate(accessor);
        }

        // Bỏ qua yêu cầu sai quyền thay vì ngắt kết nối, để các kênh hợp lệ khác vẫn hoạt động.
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
                && !subscribeGuard.canSubscribe(accessor.getUser(), accessor.getDestination())) {
            log.warn("STOMP subscription denied: destination={}", accessor.getDestination());
            return null;
        }

        // Client chỉ được gửi qua /app, không được phát thẳng sự kiện giả vào /topic hoặc /queue.
        if (StompCommand.SEND.equals(accessor.getCommand())
                && (accessor.getDestination() == null || !accessor.getDestination().startsWith(APPLICATION_PREFIX))) {
            log.warn("STOMP send denied: destination={}", accessor.getDestination());
            return null;
        }

        return message;
    }

    /**
     * Xác thực thông tin JWT của phiên STOMP.
     *
     * @param accessor đối tượng đọc và sửa header STOMP
     */
    private void authenticate(StompHeaderAccessor accessor) {
        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith(Constants.BEARER_PREFIX)) {
            throw new BadCredentialsException("Missing WebSocket access token");
        }

        String token = authHeader.substring(Constants.BEARER_PREFIX.length());
        Claims claims = jwtTokenProvider.parseToken(token);
        if (jwtTokenProvider.isResetToken(claims)) {
            throw new BadCredentialsException("Reset token cannot open a WebSocket session");
        }
        Account account = userDetailsService.loadAccountById(claims.getSubject());
        if (jwtTokenProvider.isIssuedBefore(claims, account.getPasswordChangedAt())) {
            throw new BadCredentialsException("Token was issued before the last password change");
        }
        UserPrincipal principal = userDetailsService.buildPrincipal(account);
        if (!principal.isEnabled()) {
            throw new BadCredentialsException("Account is not active");
        }
        accessor.setUser(new StompPrincipal(principal));
    }
}
