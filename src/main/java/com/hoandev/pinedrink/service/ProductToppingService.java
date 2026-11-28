package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.ProductTopping.AssignProductToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateProductToppingStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductToppingSummaryResponse;

import java.util.List;

/** Định nghĩa các thao tác nghiệp vụ topping áp dụng cho sản phẩm. */
public interface ProductToppingService {
    /**
     * Gán topping áp dụng cho sản phẩm theo yêu cầu.
     *
     * @param productId định danh sản phẩm
     * @param request dữ liệu để gán topping áp dụng cho sản phẩm
     * @return topping áp dụng cho sản phẩm sau khi xử lý
     */
    ProductToppingResponse assign(String productId, AssignProductToppingRequest request);

    /**
     * Cập nhật topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @param request dữ liệu để cập nhật topping áp dụng cho sản phẩm
     * @return topping áp dụng cho sản phẩm sau khi xử lý
     */
    ProductToppingResponse update(String productId, String productToppingId, UpdateProductToppingRequest request);

    /**
     * Cập nhật trạng thái của topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @param request dữ liệu để cập nhật trạng thái topping áp dụng cho sản phẩm
     * @return topping áp dụng cho sản phẩm sau khi xử lý
     */
    ProductToppingResponse updateStatus(String productId, String productToppingId, UpdateProductToppingStatusRequest request);

    /**
     * Vô hiệu hóa liên kết giữa sản phẩm và topping.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     */
    void delete(String productId, String productToppingId);

    /**
     * Lấy chi tiết topping áp dụng cho sản phẩm theo định danh.
     *
     * @param productId định danh sản phẩm
     * @param productToppingId định danh liên kết sản phẩm và topping
     * @return topping áp dụng cho sản phẩm sau khi xử lý
     */
    ProductToppingResponse getById(String productId, String productToppingId);

    /**
     * Liệt kê topping áp dụng cho sản phẩm.
     *
     * @param productId định danh sản phẩm
     * @return danh sách topping áp dụng cho sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductToppingSummaryResponse> getAll(String productId);

    /**
     * Liệt kê topping áp dụng cho sản phẩm đang hoạt động.
     *
     * @param productId định danh sản phẩm
     * @return danh sách topping áp dụng cho sản phẩm thỏa các điều kiện yêu cầu
     */
    List<ProductToppingSummaryResponse> getAllActive(String productId);
}
