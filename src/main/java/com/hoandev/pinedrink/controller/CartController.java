package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.CustomerProfile;
import com.hoandev.pinedrink.entity.dto.request.CartItem.AddCartItemRequest;
import com.hoandev.pinedrink.entity.dto.request.CartItem.UpdateCartItemRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.CartItem.CartResponse;
import com.hoandev.pinedrink.exception.BaseException;
import com.hoandev.pinedrink.exception.ErrorCode;
import com.hoandev.pinedrink.repository.CustomerProfileRepository;
import com.hoandev.pinedrink.security.UserPrincipal;
import com.hoandev.pinedrink.service.CartService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Cung cấp API giỏ hàng. */
@RestController
@RequestMapping("/api/v1/customer/cart")
@Slf4j
//@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;
    private final CustomerProfileRepository customerProfileRepository;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu giỏ hàng.
     *
     * @param cartService dịch vụ giỏ hàng được sử dụng
     * @param customerProfileRepository repository truy cập hồ sơ khách hàng
     */
    public CartController(CartService cartService, CustomerProfileRepository customerProfileRepository) {
        this.cartService = cartService;
        this.customerProfileRepository = customerProfileRepository;
    }

    /**
     * Lấy đang hoạt động giỏ hàng.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param branchId định danh chi nhánh
     * @return phản hồi HTTP chứa kết quả giỏ hàng
     */
    @GetMapping
    public ResponseEntity<BaseResponse<CartResponse>> getActiveCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String branchId) {
        CustomerProfile customer = getCurrentCustomer(principal);
        log.info("Getting active cart: customerId={}, branchId={}", customer.getId(), branchId);

        CartResponse response = cartService.getActiveCart(customer.getId(), branchId);
        return ResponseEntity.ok(BaseResponse.success(response, "Cart retrieved successfully"));
    }

    /**
     * Thêm mặt hàng và tùy chọn vào giỏ đang hoạt động của khách.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param request dữ liệu để thêm mặt hàng trong giỏ
     * @return phản hồi HTTP chứa kết quả giỏ hàng
     */
    @PostMapping("/items")
    public ResponseEntity<BaseResponse<CartResponse>> addItemToCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddCartItemRequest request) {
        CustomerProfile customer = getCurrentCustomer(principal);
        log.info("Adding item to cart: customerId={}, branchId={}, productId={}",
                customer.getId(), request.getBranchId(), request.getProductId());

        CartResponse response = cartService.addItemToCart(customer.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Cart item added successfully"));
    }

    /**
     * Đổi số lượng một mặt hàng trong giỏ.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param itemId định danh mặt hàng trong giỏ
     * @param request số lượng mới
     * @return phản hồi HTTP chứa giỏ hàng sau khi cập nhật
     */
    @PatchMapping("/items/{itemId}")
    public ResponseEntity<BaseResponse<CartResponse>> updateItemQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        CustomerProfile customer = getCurrentCustomer(principal);
        CartResponse response = cartService.updateItemQuantity(customer.getId(), itemId, request.getQuantity());
        return ResponseEntity.ok(BaseResponse.success(response, "Cart item updated successfully"));
    }

    /**
     * Xóa mặt hàng khỏi giỏ của khách và trả giỏ đã cập nhật.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @param itemId định danh mặt hàng
     * @return phản hồi HTTP chứa kết quả giỏ hàng
     */
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<BaseResponse<CartResponse>> removeCartItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String itemId) {
        CustomerProfile customer = getCurrentCustomer(principal);
        log.info("Removing cart item: customerId={}, itemId={}", customer.getId(), itemId);

        CartResponse response = cartService.removeCartItem(customer.getId(), itemId);
        return ResponseEntity.ok(BaseResponse.success(response, "Cart item removed successfully"));
    }

    /**
     * Lấy danh tính khách hàng đang xác thực từ ngữ cảnh bảo mật.
     *
     * @param principal danh tính đã xác thực của người thao tác
     * @return hồ sơ khách hàng sau khi xử lý
     */
    private CustomerProfile getCurrentCustomer(UserPrincipal principal) {
        if (principal == null) {
            throw new BaseException(ErrorCode.AUTH_003);
        }
        return customerProfileRepository.findByAccountId(principal.getId())
                .orElseThrow(() -> new BaseException(ErrorCode.CUSTOMER_001));
    }
}
