package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Cart;
import com.hoandev.pinedrink.entity.CartItem;
import com.hoandev.pinedrink.entity.CartItemTopping;
import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.ProductVariant;
import com.hoandev.pinedrink.entity.Topping;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartItemResponse;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartItemToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Ánh xạ giỏ hàng giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class CartMapper {

    /**
     * Ánh xạ dữ liệu giỏ hàng sang cấu trúc phản hồi của API.
     *
     * @param cart giỏ hàng
     * @param items các mặt hàng
     * @return giỏ hàng sau khi xử lý
     */
    public CartResponse toResponse(Cart cart, List<CartItemResponse> items) {
        if (cart == null) {
            return null;
        }

        List<CartItemResponse> safeItems = items != null ? items : new ArrayList<>();

        return CartResponse.builder()
                .id(cart.getId())
                .status(cart.getStatus())
                .branchId(cart.getBranch() != null ? cart.getBranch().getId() : null)
                .branchName(cart.getBranch() != null ? cart.getBranch().getName() : null)
                .customerId(cart.getCustomer() != null ? cart.getCustomer().getId() : null)
                .items(safeItems)
                .totalQuantity(totalQuantity(safeItems))
                .subtotalAmount(subtotalAmount(safeItems))
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ dữ liệu giỏ hàng sang cấu trúc phản hồi của API.
     *
     * @param customerId định danh khách hàng
     * @param branchId định danh chi nhánh
     * @return giỏ hàng sau khi xử lý
     */
    public CartResponse toEmptyResponse(String customerId, String branchId) {
        return CartResponse.builder()
                .customerId(customerId)
                .branchId(branchId)
                .items(new ArrayList<>())
                .totalQuantity(0)
                .subtotalAmount(BigDecimal.ZERO)
                .build();
    }

    /**
     * Ánh xạ dữ liệu mặt hàng trong giỏ sang cấu trúc phản hồi của API.
     *
     * @param item mặt hàng
     * @param toppings danh sách topping đã chọn
     * @return mặt hàng trong giỏ sau khi xử lý
     */
    public CartItemResponse toItemResponse(CartItem item, List<CartItemToppingResponse> toppings) {
        if (item == null) {
            return null;
        }

        Product product = item.getProduct();
        ProductVariant variant = item.getVariant();
        List<CartItemToppingResponse> safeToppings = toppings != null ? toppings : new ArrayList<>();

        return CartItemResponse.builder()
                .id(item.getId())
                .productId(product != null ? product.getId() : null)
                .productCode(product != null ? product.getCode() : null)
                .productName(product != null ? product.getName() : null)
                .productImageUrl(product != null ? product.getImageUrl() : null)
                .variantId(variant != null ? variant.getId() : null)
                .variantName(variant != null ? variant.getVariantName() : null)
                .quantity(item.getQuantity())
                .sugarLevel(item.getSugarLevel())
                .iceLevel(item.getIceLevel())
                .note(item.getNote())
                .unitPrice(item.getUnitPrice())
                .toppingAmount(subtotalToppings(safeToppings))
                .totalPrice(item.getTotalPrice())
                .toppings(safeToppings)
                .build();
    }

    /**
     * Ánh xạ dữ liệu topping của mặt hàng trong giỏ sang cấu trúc phản hồi của API.
     *
     * @param itemTopping mặt hàng topping
     * @return topping của mặt hàng trong giỏ sau khi xử lý
     */
    public CartItemToppingResponse toToppingResponse(CartItemTopping itemTopping) {
        if (itemTopping == null) {
            return null;
        }

        Topping topping = itemTopping.getTopping();

        return CartItemToppingResponse.builder()
                .id(itemTopping.getId())
                .toppingId(topping != null ? topping.getId() : null)
                .toppingCode(topping != null ? topping.getCode() : null)
                .toppingName(topping != null ? topping.getName() : null)
                .quantity(itemTopping.getQuantity())
                .unitPrice(itemTopping.getUnitPrice())
                .totalPrice(itemTopping.getTotalPrice())
                .build();
    }

    /**
     * Chuyển giá trị sang kiểu talQuantity.
     *
     * @param items các mặt hàng
     * @return giá trị sang kiểu talQuantity
     */
    private Integer totalQuantity(List<CartItemResponse> items) {
        return items.stream()
                .map(CartItemResponse::getQuantity)
                .filter(quantity -> quantity != null)
                .reduce(0, Integer::sum);
    }

    /**
     * Tính tổng tiền các mặt hàng trong giỏ trước các khoản ngoài giỏ.
     *
     * @param items các mặt hàng
     * @return tổng tiền các mặt hàng trong giỏ trước các khoản ngoài giỏ
     */
    private BigDecimal subtotalAmount(List<CartItemResponse> items) {
        return items.stream()
                .map(CartItemResponse::getTotalPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Tính tổng tiền topping của mặt hàng.
     *
     * @param toppings danh sách topping đã chọn
     * @return tổng tiền topping của mặt hàng
     */
    private BigDecimal subtotalToppings(List<CartItemToppingResponse> toppings) {
        return toppings.stream()
                .map(CartItemToppingResponse::getTotalPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
