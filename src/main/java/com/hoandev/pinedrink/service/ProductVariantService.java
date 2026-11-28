package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductVariantStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantSummaryResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Định nghĩa các thao tác nghiệp vụ biến thể sản phẩm. */
public interface ProductVariantService {
    /**
     * Tạo biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param request dữ liệu để tạo biến thể sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    ProductVariantResponse create(String productId, CreateProductVariantRequest request);

    /**
     * Cập nhật biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @param request dữ liệu để cập nhật biến thể sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    ProductVariantResponse update(String productId, String variantId, UpdateProductVariantRequest request);

    /**
     * Cập nhật trạng thái của biến thể sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @param request dữ liệu để cập nhật trạng thái biến thể sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    ProductVariantResponse updateStatus(String productId, String variantId, UpdateProductVariantStatusRequest request);

    /**
     * Vô hiệu hóa biến thể của sản phẩm được chỉ định.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     */
    void delete(String productId, String variantId);

    /**
     * Lấy chi tiết biến thể sản phẩm theo định danh.
     *
     * @param productId định danh sản phẩm
     * @param variantId định danh biến thể sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    ProductVariantResponse getById(String productId, String variantId);

    /**
     * Lấy một trang biến thể sản phẩm theo bộ lọc của yêu cầu.
     *
     * @param productId định danh sản phẩm
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu biến thể sản phẩm cùng thông tin phân trang
     */
    PageResponse<ProductVariantSummaryResponse> getAll(String productId, Pageable pageable);

    /**
     * Liệt kê biến thể sản phẩm đang hoạt động.
     *
     * @param productId định danh sản phẩm
     * @return danh sách biến thể sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductVariantSummaryResponse> getAllActive(String productId);

    /**
     * Liệt kê biến thể đang hoạt động cùng thông tin sản phẩm.
     *
     * @return danh sách biến thể sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductVariantSummaryResponse> getAllActiveForProducts();
}
