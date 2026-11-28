package com.hoandev.pinedrink.entity.dto.report;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/** Dữ liệu báo cáo danh mục sản phẩm được trao đổi qua API. */
@Getter
@Builder
public class ProductCatalogReportDto {
    private String title;
    private String generatedAt;
    private String statusFilter;
    private String categoryFilter;
    private String totalProducts;
    private List<ProductCatalogReportItemDto> items;
}
