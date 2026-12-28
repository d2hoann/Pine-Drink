package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.enums.ProductStatus;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportDto;
import com.hoandev.pinedrink.entity.dto.report.ProductCatalogReportItemDto;
import com.hoandev.pinedrink.repository.result.ProductCatalogResult;
import com.hoandev.pinedrink.utils.Constants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Ánh xạ báo cáo danh mục sản phẩm giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class ProductCatalogReportMapper {

    private static final DecimalFormat VND_FORMATTER = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));

    /**
     * Chuyển giá trị sang kiểu ReportDto.
     *
     * @param products danh sách sản phẩm
     * @param statusFilter trạng thái cần lọc
     * @param categoryFilter bộ lọc danh mục
     * @return báo cáo danh mục sản phẩm sau khi xử lý
     */
    public ProductCatalogReportDto toReportDto(
            List<ProductCatalogResult> products,
            String statusFilter,
            String categoryFilter
    ) {
        return ProductCatalogReportDto.builder()
                .title("DANH SÁCH SẢN PHẨM")
                .generatedAt(LocalDateTime.now().format(Constants.DATE_TIME_FORMAT))
                .statusFilter(statusFilter == null ? "Tất cả" : statusLabel(statusFilter))
                .categoryFilter(categoryLabel(products, categoryFilter))
                .totalProducts(String.valueOf(products.size()))
                .items(products.stream()
                        .map(this::toItemDto)
                        .toList())
                .build();
    }

    /**
     * Chuyển giá trị sang kiểu ItemDto.
     *
     * @param product sản phẩm
     * @return dòng báo cáo danh mục sản phẩm sau khi xử lý
     */
    private ProductCatalogReportItemDto toItemDto(ProductCatalogResult product) {
        return ProductCatalogReportItemDto.builder()
                .productCode(product.getProductCode())
                .productName(product.getProductName())
                .categoryName(product.getCategoryName())
                .basePrice(formatVnd(product.getBasePrice()))
                .status(statusLabel(product.getStatus()))
                .preparationMinutes(String.valueOf(product.getPreparationMinutes()))
                .featured(formatBoolean(product.getFeatured()))
                .bestSeller(formatBoolean(product.getBestSeller()))
                .variants(defaultText(product.getVariants(), "-"))
                .createdAt(product.getCreatedAt().format(Constants.DATE_TIME_FORMAT))
                .build();
    }

    /**
     * Đổi mã trạng thái sang tên hiển thị giống trên màn hình quản trị.
     *
     * @param status mã trạng thái sản phẩm
     * @return tên trạng thái tiếng Việt
     */
    private String statusLabel(String status) {
        return switch (ProductStatus.valueOf(status)) {
            case ACTIVE -> "Đang bán";
            case INACTIVE -> "Tạm ẩn";
            case OUT_OF_STOCK -> "Hết hàng";
        };
    }

    /**
     * Lấy tên danh mục đang lọc; mọi dòng đều thuộc danh mục này nên đọc từ dòng đầu.
     *
     * @param products danh sách sản phẩm đã lọc
     * @param categoryFilter mã định danh danh mục cần lọc
     * @return tên danh mục hiển thị trên báo cáo
     */
    private String categoryLabel(List<ProductCatalogResult> products, String categoryFilter) {
        if (categoryFilter == null) {
            return "Tất cả";
        }
        return products.isEmpty() ? "Không có sản phẩm" : products.get(0).getCategoryName();
    }

    /**
     * Định dạng Vnd để sử dụng trong kết quả.
     *
     * @param amount số tiền tính bằng đồng
     * @return Vnd để sử dụng trong kết quả
     */
    private String formatVnd(BigDecimal amount) {
        return VND_FORMATTER.format(amount == null ? BigDecimal.ZERO : amount) + " đ";
    }

    /**
     * Định dạng Boolean để sử dụng trong kết quả.
     *
     * @param value giá trị
     * @return Boolean để sử dụng trong kết quả
     */
    private String formatBoolean(Boolean value) {
        return Boolean.TRUE.equals(value) ? "Có" : "Không";
    }

    /**
     * Lấy giá trị mặc định của văn bản.
     *
     * @param value giá trị
     * @param defaultValue giá trị dự phòng khi thiếu dữ liệu
     * @return giá trị mặc định của văn bản
     */
    private String defaultText(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
