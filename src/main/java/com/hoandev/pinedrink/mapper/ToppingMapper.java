package com.hoandev.pinedrink.mapper;

import com.hoandev.pinedrink.entity.Topping;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateToppingRequest;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingSummaryResponse;
import org.springframework.stereotype.Component;

/** Ánh xạ topping giữa dữ liệu nghiệp vụ và các kiểu trao đổi của API. */
@Component
public class ToppingMapper {

    /**
     * Ánh xạ dữ liệu topping sang cấu trúc phản hồi của API.
     *
     * @param topping topping
     * @return topping sau khi xử lý
     */
    public ToppingResponse toResponse(Topping topping) {
        if (topping == null) {
            return null;
        }

        return ToppingResponse.builder()
                .id(topping.getId())
                .code(topping.getCode())
                .name(topping.getName())
                .price(topping.getPrice())
                .imageUrl(topping.getImageUrl())
                .groupName(topping.getGroupName())
                .status(topping.getStatus())
                .createdAt(topping.getCreatedAt())
                .updatedAt(topping.getUpdatedAt())
                .build();
    }

    /**
     * Ánh xạ thông tin tóm tắt topping để hiển thị trong danh sách.
     *
     * @param topping topping
     * @return dữ liệu topping được trả cho bên gọi
     */
    public ToppingSummaryResponse toSummaryResponse(Topping topping) {
        if (topping == null) {
            return null;
        }

        return ToppingSummaryResponse.builder()
                .id(topping.getId())
                .code(topping.getCode())
                .name(topping.getName())
                .price(topping.getPrice())
                .imageUrl(topping.getImageUrl())
                .groupName(topping.getGroupName())
                .status(topping.getStatus())
                .build();
    }

    /**
     * Ánh xạ dữ liệu đầu vào để tạo bản ghi topping.
     *
     * @param request dữ liệu để tạo topping
     * @return topping sau khi xử lý
     */
    public Topping toEntity(CreateToppingRequest request) {
        if (request == null) {
            return null;
        }

        Topping topping = new Topping();
        topping.setName(request.getName());
        topping.setPrice(request.getPrice());
        topping.setImageUrl(request.getImageUrl());
        topping.setGroupName(request.getGroupName());
        return topping;
    }

    /**
     * Áp dụng dữ liệu thay đổi lên đối tượng topping hiện có.
     *
     * @param topping topping
     * @param request dữ liệu để cập nhật topping
     */
    public void updateEntity(Topping topping, UpdateToppingRequest request) {
        if (topping == null || request == null) {
            return;
        }

        if (request.getName() != null) {
            topping.setName(request.getName());
        }
        if (request.getPrice() != null) {
            topping.setPrice(request.getPrice());
        }
        if (request.getImageUrl() != null) {
            topping.setImageUrl(request.getImageUrl());
        }
        if (request.getGroupName() != null) {
            topping.setGroupName(request.getGroupName());
        }
        if (request.getStatus() != null) {
            topping.setStatus(request.getStatus().getValue());
        }
    }
}
