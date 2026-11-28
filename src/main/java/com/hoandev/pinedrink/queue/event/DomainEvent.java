package com.hoandev.pinedrink.queue.event;

import java.io.Serializable;
import java.time.Instant;

/**
 * Base contract for all domain events published through the messaging layer.
 * <p>
 * Every event carries a unique identifier, a type discriminator, a timestamp,
 * and the name of the originating service for traceability.
 */
public interface DomainEvent extends Serializable {
    /**
     * Unique event identifier (UUID).
     *
     * @return định danh của sự kiện
     */
    String eventId();
    /**
     * Event type discriminator, e.g. {@code "EMAIL_OTP_VERIFICATION"}.
     *
     * @return mã loại sự kiện
     */
    String eventType();
    /**
     * Timestamp of when the event occurred.
     *
     * @return thời điểm sự kiện phát sinh
     */
    Instant occurredAt();
    /**
     * Name of the service that published the event.
     *
     * @return tên nguồn phát sự kiện
     */
    String source();
}
