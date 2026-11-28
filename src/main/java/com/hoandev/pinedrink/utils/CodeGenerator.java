package com.hoandev.pinedrink.utils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Sinh mã nghiệp vụ dựa trên tiền tố, thời gian và bộ đếm Redis. */
@Component
public class CodeGenerator {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param stringRedisTemplate client Redis cho khóa và giá trị dạng chuỗi
     */
    public CodeGenerator(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    private static final String KEY_PATTERN = "code:seq:%s:%s";
    private static final String KEY_PATTERN_SCOPE = "code:seq:%s:%s:%s";
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Sinh mã nghiệp vụ từ tiền tố và bộ đếm Redis.
     *
     * @param prefix tiền tố của mã nghiệp vụ
     * @return mã nghiệp vụ đã sinh
     */
    public String generate(String prefix) {
        String date = LocalDate.now().format(DTF);
        String key = String.format(KEY_PATTERN, prefix, date);
        long seq = incrementAndExpire(key);
        return String.format("%s-%s-%04d", prefix, date, seq);
    }

    /**
     * Sinh mã nghiệp vụ từ tiền tố và bộ đếm Redis.
     *
     * @param prefix tiền tố của mã nghiệp vụ
     * @param scopeId định danh phạm vi phân quyền
     * @return mã nghiệp vụ đã sinh
     */
    public String generate(String prefix, String scopeId) {
        String date = LocalDate.now().format(DTF);
        String key = String.format(KEY_PATTERN_SCOPE, prefix, scopeId, date);
        long seq = incrementAndExpire(key);
        return String.format("%s-%s-%04d", prefix, date, seq);
    }

    /**
     * Tăng bộ đếm cấp mã và thiết lập thời hạn cho khóa Redis.
     *
     * @param key khóa
     * @return giá trị bộ đếm sau khi tăng
     */
    private long incrementAndExpire(String key) {
        Long seq = stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, Duration.ofDays(3));
        return seq;
    }
}
