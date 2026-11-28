package com.hoandev.pinedrink.entity.enums;

/** Các hạng của tài khoản tích điểm. */
public enum LoyaltyTier implements BaseEnum {
    /** Giá trị Loyalty Tier mang mã {@code SILVER}. */
    SILVER("SILVER"),
    /** Giá trị Loyalty Tier mang mã {@code GOLD}. */
    GOLD("GOLD"),
    /** Giá trị Loyalty Tier mang mã {@code PLATINUM}. */
    PLATINUM("PLATINUM"),
    /** Giá trị Loyalty Tier mang mã {@code DIAMOND}. */
    DIAMOND("DIAMOND");

    private final String value;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param value giá trị
     */
    LoyaltyTier(String value) {
        this.value = value;
    }

    /** {@inheritDoc} */
    @Override
    public String getValue() {
        return value;
    }
}
