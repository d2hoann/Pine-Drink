package com.hoandev.pinedrink.repository.custom;

import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import com.hoandev.pinedrink.repository.result.ProductCatalogResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;


/** Truy vấn mở rộng cho sản phẩm. */
public interface ProductRepositoryCustom {
    Page<ProductSummaryResponse> searchProductPicker(String query, String categoryId, String status, Pageable pageable);

    /**
     * Lấy danh sách sản phẩm dùng cho báo cáo danh mục sản phẩm.
     * Kết quả gồm thông tin sản phẩm, danh mục và danh sách biến thể đã gộp thành chuỗi.
     *
     * @param status trạng thái sản phẩm cần lọc, truyền null để lấy tất cả trạng thái
     * @param categoryId id danh mục cần lọc, truyền null để lấy tất cả danh mục
     * @return danh sách sản phẩm cho báo cáo, sắp xếp theo danh mục rồi tên sản phẩm
     * @param fromDate ngày bắt đầu lọc
     * @param toDate ngày kết thúc lọc
     */
    List<ProductCatalogResult> findProductCatalogReport(String status, String categoryId, LocalDateTime fromDate, LocalDateTime toDate);
}
