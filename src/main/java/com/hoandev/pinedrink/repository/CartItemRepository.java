package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu mặt hàng trong giỏ. */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, String> {
    /**
     * Tìm mặt hàng trong giỏ theo định danh giỏ hàng.
     *
     * @param cartId định danh giỏ hàng
     * @return danh sách mặt hàng trong giỏ thỏa các điều kiện yêu cầu
     */
    List<CartItem> findByCartId(String cartId);

    /**
     * Tìm mặt hàng có cùng lựa chọn.
     *
     * @param cartId định danh giỏ hàng
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @param sugarLevel mức đường được chọn
     * @param iceLevel mức đá được chọn
     * @param note nội dung ghi chú
     * @return danh sách mặt hàng trong giỏ thỏa các điều kiện yêu cầu
     */
    @Query("""
            SELECT i FROM CartItem i
            WHERE i.cart.id = :cartId
              AND i.product.id = :productId
              AND ((:variantId IS NULL AND i.variant IS NULL) OR i.variant.id = :variantId)
              AND i.sugarLevel = :sugarLevel
              AND i.iceLevel = :iceLevel
              AND COALESCE(i.note, '') = COALESCE(:note, '')
            """)
    List<CartItem> findMatchingItems(
            @Param("cartId") String cartId,
            @Param("productId") String productId,
            @Param("variantId") String variantId,
            @Param("sugarLevel") String sugarLevel,
            @Param("iceLevel") String iceLevel,
            @Param("note") String note);
}
