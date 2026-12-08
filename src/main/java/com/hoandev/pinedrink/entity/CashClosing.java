package com.hoandev.pinedrink.entity;

import com.hoandev.pinedrink.entity.enums.ReconciliationChannel;
import com.hoandev.pinedrink.repository.result.ReconciliationTotal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Phiếu chốt quỹ duy nhất theo chi nhánh và ngày, kèm số liệu tại lúc gửi duyệt. */
@Entity
@Getter
@Setter
@Table(name = "rp_cash_closing")
@SqlResultSetMapping(name = "ReconciliationTotalMapping", classes = @ConstructorResult(
        targetClass = ReconciliationTotal.class,
        columns = {
                @ColumnResult(name = "channel", type = String.class),
                @ColumnResult(name = "transactionCount", type = Long.class),
                @ColumnResult(name = "paidAmount", type = BigDecimal.class)
        }))
public class CashClosing extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false, updatable = false)
    private Branch branch;

    @Column(name = "business_date", nullable = false, updatable = false)
    private LocalDate businessDate;

    @Column(name = "opening_cash", nullable = false, precision = 18, scale = 2)
    private BigDecimal openingCash;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "channels", nullable = false)
    private List<Channel> channels;

    @Column(length = 500)
    private String note;

    @Version
    private Long version;

    @Column(name = "submitted_by_name", nullable = false)
    private String submittedByName;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by", columnDefinition = "CHAR(36)")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String approvedBy;

    @Column(name = "approved_by_name")
    private String approvedByName;

    /** Số liệu chốt của một kênh. Tiền đầu ngày chỉ thuộc dòng tiền mặt. */
    public record Channel(
            ReconciliationChannel channel, long transactionCount, BigDecimal paidAmount,
            BigDecimal expectedAmount, BigDecimal actualAmount, BigDecimal difference) {
    }
}
