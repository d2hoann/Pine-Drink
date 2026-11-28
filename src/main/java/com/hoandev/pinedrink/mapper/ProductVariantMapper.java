package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Product;
import com.hoandev.pinedrink.entity.ProductVariant;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductVariantRequest;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductVariantSummaryResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Ánh xạ biến thể sản phẩm giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class ProductVariantMapper {

    /**
     * Ánh xạ dữ liệu biến thể sản phẩm sang cấu trúc phản hồi của API.
     *
     * @param variant biến thể
     * @return biến thể sản phẩm sau khi xử lý
     */
    public ProductVariantResponse toResponse(ProductVariant variant) {
        if (variant == null) {
            return null;
        }

        Product product = variant.getProduct();
        BigDecimal basePrice = product != null && product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO;
        BigDecimal priceDelta = variant.getPriceDelta() != null ? variant.getPriceDelta() : BigDecimal.ZERO;

        return ProductVariantResponse.builder()
                .id(variant.getId())
                .productId(product != null ? product.getId() : null)
                .productCode(product != null ? product.getCode() : null)
                .productName(product != null ? product.getName() : null)
                .variantCode(variant.getVariantCode())
                .variantName(variant.getVariantName())
                .sizeLabel(variant.getSizeLabel())
                .priceDelta(priceDelta)
                .finalPrice(basePrice.add(priceDelta))
                .displayOrder(variant.getDisplayOrder())
                .status(variant.getStatus())
                .createdAt(variant.getCreatedAt())
                .updatedAt(variant.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ thông tin tóm tắt biến thể sản phẩm để hiển thị trong danh sách.
     *
     * @param variant biến thể
     * @return dữ liệu biến thể sản phẩm được trả cho bên gọi
     */
    public ProductVariantSummaryResponse toSummaryResponse(ProductVariant variant) {
        if (variant == null) {
            return null;
        }

        Product product = variant.getProduct();
        BigDecimal basePrice = product != null && product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO;
        BigDecimal priceDelta = variant.getPriceDelta() != null ? variant.getPriceDelta() : BigDecimal.ZERO;

        return ProductVariantSummaryResponse.builder()
                .id(variant.getId())
                .productId(product != null ? product.getId() : null)
                .variantCode(variant.getVariantCode())
                .variantName(variant.getVariantName())
                .sizeLabel(variant.getSizeLabel())
                .priceDelta(priceDelta)
                .finalPrice(basePrice.add(priceDelta))
                .displayOrder(variant.getDisplayOrder())
                .status(variant.getStatus())
                .build();
    }

    /**
     * Ánh xạ dữ liệu đầu vào để tạo bản ghi biến thể sản phẩm.
     *
     * @param request dữ liệu để tạo biến thể sản phẩm
     * @param product sản phẩm
     * @return biến thể sản phẩm sau khi xử lý
     */
    public ProductVariant toEntity(CreateProductVariantRequest request, Product product) {
        if (request == null) {
            return null;
        }

        ProductVariant variant = new ProductVariant();
        variant.setVariantName(request.getVariantName());
        variant.setSizeLabel(request.getSizeLabel());
        variant.setPriceDelta(request.getPriceDelta() != null ? request.getPriceDelta() : BigDecimal.ZERO);
        variant.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);
        variant.setProduct(product);
        return variant;
    }

    /**
     * Áp dụng dữ liệu thay đổi lên đối tượng biến thể sản phẩm hiện có.
     *
     * @param variant biến thể
     * @param request dữ liệu để cập nhật biến thể sản phẩm
     */
    public void updateEntity(ProductVariant variant, UpdateProductVariantRequest request) {
        if (variant == null || request == null) {
            return;
        }

        if (request.getVariantName() != null) {
            variant.setVariantName(request.getVariantName());
        }
        if (request.getSizeLabel() != null) {
            variant.setSizeLabel(request.getSizeLabel());
        }
        if (request.getPriceDelta() != null) {
            variant.setPriceDelta(request.getPriceDelta());
        }
        if (request.getDisplayOrder() != null) {
            variant.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getStatus() != null) {
            variant.setStatus(request.getStatus().getValue());
        }
    }
}
