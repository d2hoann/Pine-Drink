package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.CartItem;
import com.hoandev.pinedrink.entity.dto.request.CartItem.AddCartItemRequest;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartResponse;

/** Định nghĩa các thao tác nghiệp vụ giỏ hàng. */
public interface CartService {
    /**
     * Get the active cart for a specific customer and branch.
     *
     * @param customerId the ID of the customer
     * @param branchId the ID of the branch
     * @return the active cart response
     */
    CartResponse getActiveCart(String customerId, String branchId);
    /**
     * Add an item to the cart.
     *
     * @param customerId the ID of the customer
     * @param request the request containing the item details
     * @return the updated cart response
     */
    CartResponse addItemToCart(String customerId, AddCartItemRequest request);

    /**
     * Đổi số lượng một mặt hàng trong giỏ. Số lượng bằng 0 sẽ xóa mặt hàng.
     *
     * @param customerId định danh khách hàng
     * @param itemId định danh mặt hàng trong giỏ
     * @param quantity số lượng mới
     * @return giỏ hàng sau khi cập nhật
     */
    CartResponse updateItemQuantity(String customerId, String itemId, int quantity);

    /**
     * Xóa mặt hàng khỏi giỏ của khách và trả giỏ đã cập nhật.
     *
     * @param customerId định danh khách hàng
     * @param itemId định danh mặt hàng
     * @return giỏ hàng sau khi xử lý
     */
    CartResponse removeCartItem(String customerId, String itemId);

}
