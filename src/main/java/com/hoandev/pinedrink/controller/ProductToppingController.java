package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.ProductTopping.AssignProductToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductToppingStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductToppingSummaryResponse;
import com.hoandev.pinedrink.service.ProductToppingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Cung cấp API topping áp dụng cho sản phẩm. */
@RestController
@RequestMapping("/api/v1/products/{productId}/toppings")
@Slf4j
public class ProductToppingController {

    private final ProductToppingService productToppingService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu topping áp dụng cho sản phẩm.
     *
     * @param productToppingService dịch vụ topping áp dụng cho sản phẩm được sử dụng
     */
    public ProductToppingController(ProductToppingService productToppingService) {
        this.productToppingService = productToppingService;
    }

    /**
     * Gán topping áp dụng cho sản phẩm theo yêu cầu.
     *
     * @param productId định danh sản phẩm
     * @param request dữ liệu để gán topping áp dụng cho sản phẩm
     * @return phản hồi HTTP chứa kết quả topping áp dụng cho sản phẩm
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PERM_TOPPING_CREATE')")
    public ResponseEntity<BaseResponse<ProductToppingResponse>> assign(
            @PathVariable String productId,
            @Valid @RequestBody AssignProductToppingRequest request) {
        log.info("Assigning topping to product: productId={}", productId);
        ProductToppingResponse response = productToppingService.assign(productId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Product topping assigned successfully"));
    }

    /**
     * Cập nhật topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @param request dữ liệu để cập nhật topping áp dụng cho sản phẩm
     * @return phản hồi HTTP chứa kết quả topping áp dụng cho sản phẩm
     */
    @PutMapping("/{productToppingId}")
    @PreAuthorize("hasAuthority('PERM_TOPPING_UPDATE')")
    public ResponseEntity<BaseResponse<ProductToppingResponse>> update(
            @PathVariable String productId,
            @PathVariable String productToppingId,
            @Valid @RequestBody UpdateProductToppingRequest request) {
        log.info("Updating product topping: productId={}, productToppingId={}", productId, productToppingId);
        ProductToppingResponse response = productToppingService.update(productId, productToppingId, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product topping updated successfully"));
    }

    /**
     * Cập nhật trạng thái của topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @param request dữ liệu để cập nhật trạng thái topping áp dụng cho sản phẩm
     * @return phản hồi HTTP chứa kết quả topping áp dụng cho sản phẩm
     */
    @PatchMapping("/{productToppingId}/status")
    @PreAuthorize("hasAuthority('PERM_TOPPING_UPDATE')")
    public ResponseEntity<BaseResponse<ProductToppingResponse>> updateStatus(
            @PathVariable String productId,
            @PathVariable String productToppingId,
            @Valid @RequestBody UpdateProductToppingStatusRequest request) {
        log.info("Updating product topping status: productId={}, productToppingId={}, status={}", productId, productToppingId, request.getStatus());
        ProductToppingResponse response = productToppingService.updateStatus(productId, productToppingId, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product topping status updated successfully"));
    }

    /**
     * Vô hiệu hóa liên kết giữa sản phẩm và topping.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @DeleteMapping("/{productToppingId}")
    @PreAuthorize("hasAuthority('PERM_TOPPING_DELETE')")
    public ResponseEntity<BaseResponse<Void>> delete(
            @PathVariable String productId,
            @PathVariable String productToppingId) {
        log.info("Deleting product topping: productId={}, productToppingId={}", productId, productToppingId);
        productToppingService.delete(productId, productToppingId);
        return ResponseEntity.ok(BaseResponse.success(null, "Product topping deleted successfully"));
    }

    /**
     * Lấy chi tiết topping áp dụng cho sản phẩm theo định danh.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @return phản hồi HTTP chứa kết quả topping áp dụng cho sản phẩm
     */
    @GetMapping("/{productToppingId}")
    public ResponseEntity<BaseResponse<ProductToppingResponse>> getById(
            @PathVariable String productId,
            @PathVariable String productToppingId) {
        log.info("Getting product topping: productId={}, productToppingId={}", productId, productToppingId);
        ProductToppingResponse response = productToppingService.getById(productId, productToppingId);
        return ResponseEntity.ok(BaseResponse.success(response, "Product topping retrieved successfully"));
    }

    /**
     * Liệt kê topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @return phản hồi HTTP chứa danh sách topping áp dụng cho sản phẩm
     */
    @GetMapping
    public ResponseEntity<BaseResponse<List<ProductToppingSummaryResponse>>> getAll(@PathVariable String productId) {
        log.info("Getting product toppings: productId={}", productId);
        List<ProductToppingSummaryResponse> response = productToppingService.getAll(productId);
        return ResponseEntity.ok(BaseResponse.success(response, "Product toppings retrieved successfully"));
    }

    /**
     * Liệt kê topping áp dụng cho sản phẩm đang hoạt động.
     *
     * @param productId định danh sản phẩm
     * @return phản hồi HTTP chứa danh sách topping áp dụng cho sản phẩm
     */
    @GetMapping("/active")
    public ResponseEntity<BaseResponse<List<ProductToppingSummaryResponse>>> getAllActive(@PathVariable String productId) {
        log.info("Getting active product toppings: productId={}", productId);
        List<ProductToppingSummaryResponse> response = productToppingService.getAllActive(productId);
        return ResponseEntity.ok(BaseResponse.success(response, "Active product toppings retrieved successfully"));
    }
}
