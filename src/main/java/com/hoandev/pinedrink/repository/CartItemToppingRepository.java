package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.CartItemTopping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Truy vấn và lưu dữ liệu topping của mặt hàng trong giỏ. */
@Repository
public interface CartItemToppingRepository extends JpaRepository<CartItemTopping, String> {
    /**
     * Tìm topping của mặt hàng trong giỏ theo định danh mặt hàng trong giỏ.
     *
     * @param cartItemId định danh mặt hàng trong giỏ
     * @return danh sách topping của mặt hàng trong giỏ thỏa các điều kiện yêu cầu
     */
    List<CartItemTopping> findByCartItemId(String cartItemId);
    
    /**
     * Tìm topping của mặt hàng trong giỏ theo định danh mặt hàng trong giỏ nằm trong danh sách.
     *
     * @param cartItemIds danh sách định danh mặt hàng trong giỏ
     * @return danh sách topping của mặt hàng trong giỏ thỏa các điều kiện yêu cầu
     */
    @Query("SELECT t FROM CartItemTopping t WHERE t.cartItem.id IN :cartItemIds")
    List<CartItemTopping> findByCartItemIdIn(@Param("cartItemIds") List<String> cartItemIds);

    /**
     * Xóa topping của mặt hàng trong giỏ theo định danh mặt hàng trong giỏ.
     *
     * @param cartItemId định danh mặt hàng trong giỏ
     */
    void deleteByCartItemId(String cartItemId);
}
