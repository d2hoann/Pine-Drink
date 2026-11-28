package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductVariantStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantSummaryResponse;
import com.hoandev.pinedrink.service.ProductVariantService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

/** Cung cấp API biến thể sản phẩm. */
@RestController
@RequestMapping("/api/v1/products/{productId}/variants")
@Slf4j
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu biến thể sản phẩm.
     *
     * @param productVariantService dịch vụ biến thể sản phẩm được sử dụng
     */
    public ProductVariantController(ProductVariantService productVariantService) {
        this.productVariantService = productVariantService;
    }

    /**
     * Tạo biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param request dữ liệu để tạo biến thể sản phẩm
     * @return phản hồi HTTP chứa kết quả biến thể sản phẩm
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PRODUCT_CREATE')")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> create(
            @PathVariable String productId,
            @Valid @RequestBody CreateProductVariantRequest request) {
        log.info("Creating product variant for productId={}", productId);
        ProductVariantResponse response = productVariantService.create(productId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Product variant created successfully"));
    }

    /**
     * Cập nhật biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @param request dữ liệu để cập nhật biến thể sản phẩm
     * @return phản hồi HTTP chứa kết quả biến thể sản phẩm
     */
    @PutMapping("/{variantId}")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> update(
            @PathVariable String productId,
            @PathVariable String variantId,
            @Valid @RequestBody UpdateProductVariantRequest request) {
        log.info("Updating product variant: productId={}, variantId={}", productId, variantId);
        ProductVariantResponse response = productVariantService.update(productId, variantId, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product variant updated successfully"));
    }

    /**
     * Cập nhật trạng thái của biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @param request dữ liệu để cập nhật trạng thái biến thể sản phẩm
     * @return phản hồi HTTP chứa kết quả biến thể sản phẩm
     */
    @PatchMapping("/{variantId}/status")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> updateStatus(
            @PathVariable String productId,
            @PathVariable String variantId,
            @Valid @RequestBody UpdateProductVariantStatusRequest request) {
        log.info("Updating product variant status: productId={}, variantId={}, status={}", productId, variantId, request.getStatus());
        ProductVariantResponse response = productVariantService.updateStatus(productId, variantId, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product variant status updated successfully"));
    }

    /**
     * Vô hiệu hóa biến thể của sản phẩm được chỉ định.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @DeleteMapping("/{variantId}")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_DELETE')")
    public ResponseEntity<BaseResponse<Void>> delete(
            @PathVariable String productId,
            @PathVariable String variantId) {
        log.info("Deleting product variant: productId={}, variantId={}", productId, variantId);
        productVariantService.delete(productId, variantId);
        return ResponseEntity.ok(BaseResponse.success(null, "Product variant deleted successfully"));
    }

    /**
     * Lấy chi tiết biến thể sản phẩm theo định danh.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @return phản hồi HTTP chứa kết quả biến thể sản phẩm
     */
    @GetMapping("/{variantId}")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> getById(
            @PathVariable String productId,
            @PathVariable String variantId) {
        log.info("Getting product variant: productId={}, variantId={}", productId, variantId);
        ProductVariantResponse response = productVariantService.getById(productId, variantId);
        return ResponseEntity.ok(BaseResponse.success(response, "Product variant retrieved successfully"));
    }

    /**
     * Lấy một trang biến thể sản phẩm theo bộ lọc của yêu cầu.
     *
     * @param productId định danh sản phẩm
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu biến thể sản phẩm
     */
    @GetMapping
    public ResponseEntity<BaseResponse<PageResponse<ProductVariantSummaryResponse>>> getAll(
            @PathVariable String productId,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("Getting product variants: productId={}", productId);
        PageResponse<ProductVariantSummaryResponse> response = productVariantService.getAll(productId, pageable);
        return ResponseEntity.ok(BaseResponse.success(response, "Product variants retrieved successfully"));
    }

    /**
     * Liệt kê biến thể sản phẩm đang hoạt động.
     *
     * @param productId định danh sản phẩm
     * @return phản hồi HTTP chứa danh sách biến thể sản phẩm
     */
    @GetMapping("/active")
    public ResponseEntity<BaseResponse<List<ProductVariantSummaryResponse>>> getAllActive(@PathVariable String productId) {
        log.info("Getting active product variants: productId={}", productId);
        List<ProductVariantSummaryResponse> response = productVariantService.getAllActive(productId);
        return ResponseEntity.ok(BaseResponse.success(response, "Active product variants retrieved successfully"));
    }
}
