package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.ChatRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Truy vấn và lưu dữ liệu cuộc trò chuyện. */
@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, String> {
    /**
     * Tìm cuộc trò chuyện theo định danh khách hàng tài khoản, định danh chi nhánh, trạng thái.
     *
     * @param customerAccountId định danh khách hàng tài khoản
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @return cuộc trò chuyện tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<ChatRoom> findByCustomerAccountIdAndBranchIdAndStatus(String customerAccountId, String branchId, String status);

    /**
     * Finds chat rooms by customer account ID and status, ordered by last message date and creation date in descending order.
     *
     * @param accountId The ID of the customer account
     * @param status    The status of the chat rooms
     * @param pageable  The pagination information
     * @return A page of chat rooms matching the criteria
     */
    Page<ChatRoom> findByCustomerAccountIdAndStatusOrderByLastMessageAtDescCreatedAtDesc(String accountId, String status, Pageable pageable);

    /**
     * Tìm cuộc trò chuyện theo định danh chi nhánh, trạng thái và sắp xếp theo thời điểm tin nhắn gần nhất,
     * thời điểm tạo.
     *
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu cuộc trò chuyện cùng thông tin phân trang
     */
    Page<ChatRoom> findByBranchIdAndStatusOrderByLastMessageAtDescCreatedAtDesc(String branchId, String status, Pageable pageable);

    /**
     * Tìm cuộc trò chuyện theo trạng thái và sắp xếp theo thời điểm tin nhắn gần nhất, thời điểm tạo.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu cuộc trò chuyện cùng thông tin phân trang
     */
    Page<ChatRoom> findByStatusOrderByLastMessageAtDescCreatedAtDesc(String status, Pageable pageable);
}
