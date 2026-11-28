package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.Product.CreateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductRequest;
import com.hoandev.pinedrink.entity.dto.request.Product.UpdateProductStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductResponse;
import com.hoandev.pinedrink.entity.dto.response.Product.ProductSummaryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

/** Định nghĩa các thao tác nghiệp vụ sản phẩm. */
public interface ProductService {
    /**
     * Tạo sản phẩm.
     *
     * @param request dữ liệu để tạo sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse create(CreateProductRequest request);

    /**
     * Tạo sản phẩm và lưu ảnh khi có tệp gửi kèm.
     *
     * @param request dữ liệu để tạo sản phẩm
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse create(CreateProductRequest request, MultipartFile imageFile);

    /**
     * Cập nhật sản phẩm.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse update(String id, UpdateProductRequest request);

    /**
     * Cập nhật sản phẩm và lưu ảnh khi có tệp gửi kèm.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật sản phẩm
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse update(String id, UpdateProductRequest request, MultipartFile imageFile);

    /**
     * Cập nhật trạng thái của sản phẩm.
     *
     * @param id định danh sản phẩm
     * @param request dữ liệu để cập nhật trạng thái sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse updateStatus(String id, UpdateProductStatusRequest request);

    /**
     * Ngừng bán sản phẩm bằng cách cập nhật trạng thái.
     *
     * @param id định danh sản phẩm
     */
    void delete(String id);

    /**
     * Lấy chi tiết sản phẩm theo định danh.
     *
     * @param id định danh sản phẩm
     * @return sản phẩm sau khi xử lý
     */
    ProductResponse getById(String id);

    /**
     * Lấy trang dữ liệu tóm tắt sản phẩm theo bộ lọc được cung cấp.
     *
     * @param keyword từ khóa tìm kiếm
     * @param categoryId định danh danh mục sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu sản phẩm cùng thông tin phân trang
     */
    PageResponse<ProductSummaryResponse> getSummaries(String keyword, String categoryId, String status, Pageable pageable);

    /**
     * Lấy một trang sản phẩm theo bộ lọc của yêu cầu.
     *
     * @param keyword từ khóa tìm kiếm
     * @param categoryId định danh danh mục sản phẩm
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu sản phẩm cùng thông tin phân trang
     */
    PageResponse<ProductResponse> getAll(String keyword, String categoryId, String status, Pageable pageable);
}
