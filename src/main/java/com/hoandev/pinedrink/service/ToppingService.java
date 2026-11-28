package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.ProductTopping.CreateToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateToppingRequest;
import com.hoandev.pinedrink.entity.dto.request.ProductTopping.UpdateToppingStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ToppingSummaryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Định nghĩa các thao tác nghiệp vụ topping. */
public interface ToppingService {
    /**
     * Tạo topping.
     *
     * @param request dữ liệu để tạo topping
     * @return topping sau khi xử lý
     */
    ToppingResponse create(CreateToppingRequest request);

    /**
     * Tạo topping và lưu ảnh khi có tệp gửi kèm.
     *
     * @param request dữ liệu để tạo topping
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return topping sau khi xử lý
     */
    ToppingResponse create(CreateToppingRequest request, MultipartFile imageFile);

    /**
     * Cập nhật topping.
     *
     * @param id định danh topping
     * @param request dữ liệu để cập nhật topping
     * @return topping sau khi xử lý
     */
    ToppingResponse update(String id, UpdateToppingRequest request);

    /**
     * Cập nhật topping và lưu ảnh khi có tệp gửi kèm.
     *
     * @param id định danh topping
     * @param request dữ liệu để cập nhật topping
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return topping sau khi xử lý
     */
    ToppingResponse update(String id, UpdateToppingRequest request, MultipartFile imageFile);

    /**
     * Cập nhật trạng thái của topping.
     *
     * @param id định danh topping
     * @param request dữ liệu để cập nhật trạng thái topping
     * @return topping sau khi xử lý
     */
    ToppingResponse updateStatus(String id, UpdateToppingStatusRequest request);

    /**
     * Vô hiệu hóa topping.
     *
     * @param id định danh topping
     */
    void delete(String id);

    /**
     * Lấy chi tiết topping theo định danh.
     *
     * @param id định danh topping
     * @return topping sau khi xử lý
     */
    ToppingResponse getById(String id);

    /**
     * Lấy một trang topping theo bộ lọc của yêu cầu.
     *
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu topping cùng thông tin phân trang
     */
    PageResponse<ToppingSummaryResponse> getAll(Pageable pageable);

    /**
     * Liệt kê topping đang hoạt động.
     *
     * @return danh sách topping thỏa các điều kiện yêu cầu
     */
    List<ToppingSummaryResponse> getAllActive();
}
