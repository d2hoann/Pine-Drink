package com.hoandev.pinedrink.queue.event.email;

import com.hoandev.pinedrink.queue.event.DomainEvent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Sự kiện yêu cầu gửi email để khôi phục mật khẩu.
 * <p>
 * The {@code resetToken} is included in {@code templateData} for Thymeleaf rendering;
 * it must never be logged or exposed in plain text outside the email pipeline.
 *
 * @param to           recipient email address
 * @param subject      email subject line
 * @param templateName Thymeleaf template name (without extension)
 * @param templateData variables injected into the template (includes {@code resetToken})
 * @param metadata     auxiliary metadata for routing / tracing
 * @param eventId định danh sự kiện
 * @param eventType sự kiện loại
 * @param occurredAt thời điểm sự kiện phát sinh
 * @param source nguồn phát sinh dữ liệu
 */
public record PasswordResetEmailEvent(
        String eventId,
        String eventType,
        Instant occurredAt,
        String source,
        String to,
        String subject,
        String templateName,
        Map<String, Object> templateData,
        Map<String, Object> metadata
) implements DomainEvent {

    /**
     * Factory method that populates standard fields with defaults for the
     * password-reset flow.
     *
     * @param to            recipient email
     * @param otp           the OTP code (will be placed in template data)
     * @param expiryMinutes OTP validity duration shown in the email
     * @return sự kiện yêu cầu gửi email khôi phục mật khẩu
     */
    public static PasswordResetEmailEvent of(String to, String otp, int expiryMinutes) {
        return new PasswordResetEmailEvent(
                UUID.randomUUID().toString(),
                "EMAIL_PASSWORD_RESET",
                Instant.now(),
                "auth-service",
                to,
                "Đặt lại mật khẩu - Pine Drink",
                "password-reset",
                Map.of("otp", otp, "expiryMinutes", expiryMinutes),
                Map.of()
        );
    }

    /** {@inheritDoc} */
    @Override
    public String eventId() { return eventId; }

    /** {@inheritDoc} */
    @Override
    public String eventType() { return eventType; }

    /** {@inheritDoc} */
    @Override
    public Instant occurredAt() { return occurredAt; }

    /** {@inheritDoc} */
    @Override
    public String source() { return source; }
}
