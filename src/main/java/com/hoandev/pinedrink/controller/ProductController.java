package com.hoandev.pinedrink.controller;

import com.hoandev.pinedrink.entity.dto.request.Product.CreateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.BaseResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantSummaryResponse;
import com.hoandev.pinedrink.service.ProductService;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Cung cấp API sản phẩm. */
@RestController
@RequestMapping("/api/v1/products")
@Slf4j
public class ProductController {

    private final ProductService productService;
    private final ProductVariantService productVariantService;

    /**
     * Khởi tạo bộ điều khiển với các dịch vụ xử lý yêu cầu sản phẩm.
     *
     * @param productService dịch vụ sản phẩm được sử dụng
     * @param productVariantService dịch vụ biến thể sản phẩm được sử dụng
     */
    public ProductController(ProductService productService, ProductVariantService productVariantService) {
        this.productService = productService;
        this.productVariantService = productVariantService;
    }

    /**
     * Tạo sản phẩm.
     *
     * @param request dữ liệu để tạo sản phẩm
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PRODUCT_CREATE')")
    public ResponseEntity<BaseResponse<ProductResponse>> create(@Valid @RequestBody CreateProductRequest request) {
        log.info("Creating product for categoryId={}", request.getCategoryId());
        ProductResponse response = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Product created successfully"));
    }

    /**
     * Tạo sản phẩm từ yêu cầu multipart, có thể kèm tệp ảnh.
     *
     * @param request dữ liệu để tạo sản phẩm
     * @param file tệp gửi kèm yêu cầu
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_CREATE')")
    public ResponseEntity<BaseResponse<ProductResponse>> createWithImage(
            @Valid @RequestPart("request") CreateProductRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        log.info("Creating product with image for categoryId={}", request.getCategoryId());
        ProductResponse response = productService.create(request, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(response, "Product created successfully"));
    }

    /**
     * Cập nhật sản phẩm.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật sản phẩm
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<ProductResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request) {
        log.info("Updating product: id={}", id);
        ProductResponse response = productService.update(id, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product updated successfully"));
    }

    /**
     * Cập nhật sản phẩm từ yêu cầu multipart, có thể thay ảnh.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật sản phẩm
     * @param file tệp gửi kèm yêu cầu
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<ProductResponse>> updateWithImage(
            @PathVariable String id,
            @Valid @RequestPart("request") UpdateProductRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        log.info("Updating product with image: id={}", id);
        ProductResponse response = productService.update(id, request, file);
        return ResponseEntity.ok(BaseResponse.success(response, "Product updated successfully"));
    }

    /**
     * Cập nhật trạng thái của sản phẩm.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật trạng thái sản phẩm
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_UPDATE')")
    public ResponseEntity<BaseResponse<ProductResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductStatusRequest request) {
        log.info("Updating product status: id={}, status={}", id, request.getStatus());
        ProductResponse response = productService.updateStatus(id, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Product status updated successfully"));
    }

    /**
     * Ngừng bán sản phẩm bằng thao tác xóa mềm.
     *
     * @param id định danh sản phẩm
     * @return phản hồi HTTP chứa kết quả thao tác
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCT_DELETE')")
    public ResponseEntity<BaseResponse<Void>> delete(@PathVariable String id) {
        log.info("Deleting product: id={}", id);
        productService.delete(id);
        return ResponseEntity.ok(BaseResponse.success(null, "Product deleted successfully"));
    }

    /**
     * Lấy chi tiết sản phẩm theo định danh.
     *
     * @param id định danh sản phẩm
     * @return phản hồi HTTP chứa kết quả sản phẩm
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ProductResponse>> getById(@PathVariable String id) {
        log.info("Getting product: id={}", id);
        ProductResponse response = productService.getById(id);
        return ResponseEntity.ok(BaseResponse.success(response, "Product retrieved successfully"));
    }

    /**
     * Liệt kê biến thể đang hoạt động của các sản phẩm trong danh mục bán.
     *
     * @return phản hồi HTTP chứa danh sách biến thể sản phẩm
     */
    @GetMapping("/variants/active")
    public ResponseEntity<BaseResponse<java.util.List<ProductVariantSummaryResponse>>> getAllActiveVariants() {
        log.info("Getting active variants for active products");
        java.util.List<ProductVariantSummaryResponse> response = productVariantService.getAllActiveForProducts();
        return ResponseEntity.ok(BaseResponse.success(response, "Active product variants retrieved successfully"));
    }

    /**
     * Lấy một trang sản phẩm theo bộ lọc của yêu cầu.
     *
     * @param keyword từ khóa tìm kiếm
     * @param categoryId định danh danh mục sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return phản hồi HTTP chứa một trang dữ liệu sản phẩm
     */
    @GetMapping("/summaries")
    public ResponseEntity<BaseResponse<PageResponse<ProductSummaryResponse>>> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Getting product summaries: keyword={}, categoryId={}, status={}", keyword, categoryId, status);
        PageResponse<ProductSummaryResponse> response = productService.getSummaries(keyword, categoryId, status, pageable);
        return ResponseEntity.ok(BaseResponse.success(response, "Product summaries retrieved successfully"));
    }
}
