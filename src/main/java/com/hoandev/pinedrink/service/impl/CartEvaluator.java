package com.hoandev.pinedrink.service.impl;

import com.hoandev.pinedrink.entity.BranchProductAvailability;
import com.hoandev.pinedrink.entity.BranchToppingAvailability;
import com.hoandev.pinedrink.entity.CartItem;
import com.hoandev.pinedrink.entity.CartItemTopping;
import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.ProductVariant;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.BranchProductAvailabilityRepository;
import com.hoandev.pinedrink.repository.BranchToppingAvailabilityRepository;
import com.hoandev.pinedrink.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Đối chiếu giỏ hàng với giá và khả năng bán hiện tại của chi nhánh. */
@Component
@RequiredArgsConstructor
public class CartEvaluator {


    private final BranchProductAvailabilityRepository productAvailabilityRepository;
    private final BranchToppingAvailabilityRepository toppingAvailabilityRepository;

    /**
     * Kết quả đối chiếu giỏ hàng.
     *
     * @param problems lý do không bán được theo định danh mặt hàng, không có nếu mặt hàng vẫn bán
     * @param priceChanged {@code true} nếu có giá vừa được cập nhật
     */
    record Evaluation(Map<String, ErrorCode> problems, boolean priceChanged) {
    }

    /**
     * Cập nhật giá từng mặt hàng theo giá hiện tại và tìm mặt hàng không còn bán.
     *
     * @param branchId định danh chi nhánh
     * @param items các mặt hàng trong giỏ
     * @param toppings topping của các mặt hàng đó
     * @return lý do không bán được và dấu hiệu đổi giá
     */
    Evaluation evaluate(String branchId, List<CartItem> items, List<CartItemTopping> toppings) {
        if (items.isEmpty()) {
            return new Evaluation(Map.of(), false);
        }
        Map<String, BranchProductAvailability> availabilities = productAvailabilityRepository
                .findByBranchIdAndProductIdIn(branchId,
                        items.stream().map(item -> item.getProduct().getId()).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(availability -> availability.getProduct().getId(), Function.identity()));
        Set<String> stoppedToppings = toppings.isEmpty() ? Set.of() : toppingAvailabilityRepository
                .findByBranchIdAndToppingIdIn(branchId,
                        toppings.stream().map(topping -> topping.getTopping().getId()).collect(Collectors.toSet())).stream()
                .filter(availability -> !availability.isAvailable() || !Constants.STATUS_ACTIVE.equals(availability.getStatus()))
                .map((BranchToppingAvailability availability) -> availability.getTopping().getId())
                .collect(Collectors.toSet());
        Map<String, List<CartItemTopping>> toppingsByItem = toppings.stream()
                .collect(Collectors.groupingBy(topping -> topping.getCartItem().getId()));

        Map<String, ErrorCode> problems = new LinkedHashMap<>();
        boolean priceChanged = false;
        for (CartItem item : items) {
            BranchProductAvailability availability = availabilities.get(item.getProduct().getId());
            List<CartItemTopping> itemToppings = toppingsByItem.getOrDefault(item.getId(), List.of());
            ErrorCode problem = findProblem(item, availability, itemToppings, stoppedToppings);
            if (problem != null) {
                problems.put(item.getId(), problem);
            }
            priceChanged |= updatePrice(item, availability, itemToppings);
        }
        return new Evaluation(problems, priceChanged);
    }

    private static ErrorCode findProblem(CartItem item, BranchProductAvailability availability,
                                         List<CartItemTopping> toppings, Set<String> stoppedToppings) {
        Product product = item.getProduct();
        ProductVariant variant = item.getVariant();
        if (!Constants.STATUS_ACTIVE.equals(product.getStatus()) || !Constants.STATUS_ACTIVE.equals(product.getCategory().getStatus())) {
            return ErrorCode.PRODUCT_005;
        }
        if (variant != null && !Constants.STATUS_ACTIVE.equals(variant.getStatus())) {
            return ErrorCode.PRODUCT_009;
        }
        // Sản phẩm chưa có cấu hình riêng tại chi nhánh được coi là đang bán.
        if (availability != null && !isSellable(availability, LocalDateTime.now())) {
            return ErrorCode.PRODUCT_011;
        }
        if (toppings.stream().anyMatch(topping -> !Constants.STATUS_ACTIVE.equals(topping.getTopping().getStatus()))) {
            return ErrorCode.TOPPING_003;
        }
        return toppings.stream().anyMatch(topping -> stoppedToppings.contains(topping.getTopping().getId()))
                ? ErrorCode.TOPPING_008 : null;
    }

    private static boolean isSellable(BranchProductAvailability availability, LocalDateTime now) {
        return availability.isAvailable() && Constants.STATUS_ACTIVE.equals(availability.getStatus())
                && (availability.getAvailableFrom() == null || !now.isBefore(availability.getAvailableFrom()))
                && (availability.getAvailableTo() == null || !now.isAfter(availability.getAvailableTo()));
    }

    /** Giá món = giá riêng của chi nhánh (hoặc giá gốc) + phụ thu biến thể, topping cộng theo từng ly. */
    private static boolean updatePrice(CartItem item, BranchProductAvailability availability, List<CartItemTopping> toppings) {
        BigDecimal salePrice = availability == null ? null : availability.getSalePrice();
        BigDecimal basePrice = salePrice != null && salePrice.signum() > 0 ? salePrice : item.getProduct().getBasePrice();
        BigDecimal unitPrice = item.getVariant() == null ? basePrice : basePrice.add(item.getVariant().getPriceDelta());

        BigDecimal toppingAmount = BigDecimal.ZERO;
        boolean changed = item.getUnitPrice().compareTo(unitPrice) != 0;
        for (CartItemTopping topping : toppings) {
            BigDecimal toppingPrice = topping.getTopping().getPrice();
            if (topping.getUnitPrice().compareTo(toppingPrice) != 0) {
                changed = true;
                topping.setUnitPrice(toppingPrice);
            }
            topping.setTotalPrice(toppingPrice.multiply(BigDecimal.valueOf(topping.getQuantity())));
            toppingAmount = toppingAmount.add(topping.getTotalPrice());
        }
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(unitPrice.add(toppingAmount).multiply(BigDecimal.valueOf(item.getQuantity())));
        return changed;
    }
}
