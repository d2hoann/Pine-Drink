package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.dto.request.Category.CreateCategoryRequest;
import com.hoandev.pinedrink.entity.dto.request.Category.UpdateCategoryRequest;
import com.hoandev.pinedrink.entity.dto.request.Category.UpdateCategoryStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.Category.CategoryOptionResponse;
import com.hoandev.pinedrink.entity.dto.response.Category.CategoryResponse;
import com.hoandev.pinedrink.entity.dto.response.Category.CategorySummaryResponse;
import com.hoandev.pinedrink.entity.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Định nghĩa các thao tác nghiệp vụ danh mục sản phẩm. */
public interface CategoryService {
    /**
     * Tạo danh mục sản phẩm.
     *
     * @param request dữ liệu để tạo danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse create(CreateCategoryRequest request);

    /**
     * Tạo danh mục sản phẩm và lưu ảnh khi có tệp gửi kèm.
     *
     * @param request dữ liệu để tạo danh mục sản phẩm
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse create(CreateCategoryRequest request, MultipartFile imageFile);

    /**
     * Cập nhật danh mục sản phẩm.
     *
     * @param id định danh danh mục sản phẩm
     * @param request dữ liệu để cập nhật danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse update(String id, UpdateCategoryRequest request);

    /**
     * Cập nhật danh mục sản phẩm và lưu ảnh khi có tệp gửi kèm.
     *
     * @param id định danh danh mục sản phẩm
     * @param request dữ liệu để cập nhật danh mục sản phẩm
     * @param imageFile tệp ảnh tải lên, nếu có
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse update(String id, UpdateCategoryRequest request, MultipartFile imageFile);

    /**
     * Cập nhật trạng thái của danh mục sản phẩm.
     *
     * @param id định danh danh mục sản phẩm
     * @param request dữ liệu để cập nhật trạng thái danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse updateStatus(String id, UpdateCategoryStatusRequest request);

    /**
     * Vô hiệu hóa danh mục và đồng bộ trạng thái sản phẩm của danh mục.
     *
     * @param id định danh danh mục sản phẩm
     */
    void delete(String id);

    /**
     * Lấy chi tiết danh mục sản phẩm theo định danh.
     *
     * @param id định danh danh mục sản phẩm
     * @return danh mục sản phẩm sau khi xử lý
     */
    CategoryResponse getById(String id);

    /**
     * Lấy trang dữ liệu tóm tắt danh mục sản phẩm theo bộ lọc được cung cấp.
     *
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu danh mục sản phẩm cùng thông tin phân trang
     */
    PageResponse<CategorySummaryResponse> getSummaries(Pageable pageable);

    /**
     * Liệt kê danh mục sản phẩm đang hoạt động.
     *
     * @return danh sách danh mục sản phẩm thỏa các điều kiện yêu cầu
     */
    List<CategoryOptionResponse> getActiveOptions();
}
