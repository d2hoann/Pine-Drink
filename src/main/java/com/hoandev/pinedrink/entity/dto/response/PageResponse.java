package com.hoandev.pinedrink.entity.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Generic response wrapper for paginated API data.
 *
 * @param <T> the type of content in the page
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private int numberOfElements;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean hasNext;
    private boolean hasPrevious;

    /**
     * Creates a page response from a Spring Data page with matching content type.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param page trang nguồn hoặc chỉ số trang cần tạo
     * @return phản hồi gồm nội dung và thông tin phân trang
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .numberOfElements(page.getNumberOfElements())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Creates a page response from Spring Data page metadata and mapped content.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param page trang nguồn hoặc chỉ số trang cần tạo
     * @param content danh sách phần tử của trang
     * @return phản hồi gồm nội dung và thông tin phân trang
     */
    public static <T> PageResponse<T> from(Page<?> page, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .numberOfElements(content.size())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Creates a single-page response for already materialized content.
     *
     * @param <T> kiểu dữ liệu được bao hoặc ánh xạ
     * @param page trang nguồn hoặc chỉ số trang cần tạo
     * @param size số phần tử tối đa mỗi trang
     * @param content danh sách phần tử của trang
     * @return phản hồi gồm nội dung và thông tin phân trang
     */
    public static <T> PageResponse<T> of(int page, int size, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page)
                .size(size)
                .numberOfElements(content.size())
                .totalElements((long) content.size())
                .totalPages(1)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
}
