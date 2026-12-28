package com.hoandev.pinedrink.security;

import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

/**
 * Giới hạn số lần đăng nhập sai theo cặp IP và tên đăng nhập.
 *
 * <p>Tính theo cả tên đăng nhập để nhiều người chung một IP không khóa lẫn nhau.</p>
 */
@Component
public class LoginRateLimiter {

    private final ProxyManager<String> proxyManager;
    private final boolean enabled;
    private final BucketConfiguration configuration;

    /**
     * Khởi tạo giới hạn đăng nhập theo cấu hình ứng dụng.
     *
     * @param proxyManager nơi lưu bộ đếm dùng chung
     * @param enabled bật hoặc tắt giới hạn
     * @param limit số lần sai tối đa trong một khoảng thời gian
     * @param durationSeconds độ dài khoảng thời gian tính theo giây
     */
    public LoginRateLimiter(ProxyManager<String> proxyManager,
                            @Value("${app.rate-limit.enabled:true}") boolean enabled,
                            @Value("${app.rate-limit.endpoints.login.limit:5}") long limit,
                            @Value("${app.rate-limit.endpoints.login.duration:300}") long durationSeconds) {
        this.proxyManager = proxyManager;
        this.enabled = enabled;
        this.configuration = BucketConfiguration.builder()
                .addLimit(bandwidth -> bandwidth.capacity(limit)
                        .refillIntervally(limit, Duration.ofSeconds(durationSeconds)))
                .build();
    }

    /**
     * Trừ một lượt trước khi kiểm tra mật khẩu, từ chối khi đã hết lượt.
     *
     * @param clientIp địa chỉ IP gửi yêu cầu
     * @param username tên đăng nhập hoặc email đã nhập
     */
    public void acquire(String clientIp, String username) {
        if (enabled && !proxyManager.builder().build(key(clientIp, username), () -> configuration).tryConsume(1)) {
            throw new BaseException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }
    }

    /**
     * Xóa bộ đếm sau khi đăng nhập thành công.
     *
     * @param clientIp địa chỉ IP gửi yêu cầu
     * @param username tên đăng nhập hoặc email đã nhập
     */
    public void reset(String clientIp, String username) {
        if (enabled) {
            proxyManager.removeProxy(key(clientIp, username));
        }
    }

    private static String key(String clientIp, String username) {
        return "login_limit:" + clientIp + ":" + username.trim().toLowerCase(Locale.ROOT);
    }
}
