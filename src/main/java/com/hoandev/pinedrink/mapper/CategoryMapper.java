package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Category;
import com.hoandev.pinedrink.entity.dto.request.Category.CreateCategoryRequest;
import com.hoandev.pinedrink.entity.dto.request.Category.UpdateCategoryRequest;
import com.hoandev.pinedrink.entity.dto.response.Category.CategoryOptionResponse;
import com.hoandev.pinedrink.entity.dto.response.Category.CategoryResponse;
import com.hoandev.pinedrink.entity.dto.response.Category.CategorySummaryResponse;
import org.springframework.stereotype.Component;

/** Ánh xạ danh mục sản phẩm giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class CategoryMapper {

    /**
     * Ánh xạ dữ liệu danh mục sản phẩm sang cấu trúc phản hồi của API.
     *
     * @param category danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        return CategoryResponse.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .displayOrder(category.getDisplayOrder())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ thông tin tóm tắt danh mục sản phẩm để hiển thị trong danh sách.
     *
     * @param category danh mục sản phẩm
     * @return dữ liệu danh mục sản phẩm được trả cho bên gọi
     */
    public CategorySummaryResponse toSummaryResponse(Category category) {
        if (category == null) {
            return null;
        }

        return CategorySummaryResponse.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .imageUrl(category.getImageUrl())
                .displayOrder(category.getDisplayOrder())
                .status(category.getStatus())
                .build();
    }

    /**
     * Ánh xạ định danh và thông tin hiển thị của danh mục sản phẩm cho ô chọn.
     *
     * @param category danh mục sản phẩm
     * @return dữ liệu danh mục sản phẩm được trả cho bên gọi
     */
    public CategoryOptionResponse toOptionResponse(Category category) {
        if (category == null) {
            return null;
        }

        return CategoryOptionResponse.builder()
                .id(category.getId())
                .code(category.getCode())
                .name(category.getName())
                .imageUrl(category.getImageUrl())
                .build();
    }

    /**
     * Ánh xạ dữ liệu đầu vào để tạo bản ghi danh mục sản phẩm.
     *
     * @param request dữ liệu để tạo danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    public Category toEntity(CreateCategoryRequest request) {
        if (request == null) {
            return null;
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);
        return category;
    }

    /**
     * Áp dụng dữ liệu thay đổi lên đối tượng danh mục sản phẩm hiện có.
     *
     * @param category danh mục sản phẩm
     * @param request dữ liệu để cập nhật danh mục sản phẩm
     */
    public void updateEntity(Category category, UpdateCategoryRequest request) {
        if (category == null || request == null) {
            return;
        }

        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null) {
            category.setImageUrl(request.getImageUrl());
        }
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getStatus() != null) {
            category.setStatus(request.getStatus().getValue());
        }
    }
}
