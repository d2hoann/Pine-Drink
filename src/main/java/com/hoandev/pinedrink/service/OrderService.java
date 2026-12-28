package com.hoandev.pinedrink.service;

import java.time.LocalDate;
import java.util.Map;
import com.hoandev.pinedrink.entity.dto.request.Order.CancelOrderRequest;
import com.hoandev.pinedrink.entity.dto.request.Order.CreateOrderRequest;
import com.hoandev.pinedrink.entity.dto.request.Order.UpdateOrderStatusRequest;
import com.hoandev.pinedrink.entity.dto.response.Order.OrderListItemResponse;
import com.hoandev.pinedrink.entity.dto.response.Order.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Quản lý đặt hàng, tra cứu theo quyền và chuyển trạng thái đơn. */
public interface OrderService {
    
    /**
     * Create a new order from customer's cart
     *
     * @param customerId the ID of the customer
     * @param request the order creation request
     * @return the created order response
     */
    OrderResponse createOrder(String customerId, CreateOrderRequest request);
    
    /**
     * Get order by ID (with optional customer ID for ownership check)
     *
     * @param orderId the ID of the order
     * @param customerId the ID of the customer (optional, for ownership check)
     * @return the order response
     */
    OrderResponse getOrderById(String orderId, String customerId);

    /**
     * Lấy định danh đơn hàng By.
     *
     * @param orderId định danh đơn hàng
     * @return đơn hàng sau khi xử lý
     */
    default OrderResponse getOrderById(String orderId) {
        return getOrderById(orderId, null);
    }
    
    /**
     * Get order by order code (with optional customer ID for ownership check)
     *
     * @param orderCode the order code
     * @param customerId the ID of the customer (optional, for ownership check)
     * @return the order response
     */
    OrderResponse getOrderByCode(String orderCode, String customerId);

    /**
     * Lấy mã đơn hàng By.
     *
     * @param orderCode mã nghiệp vụ của đơn hàng
     * @return đơn hàng sau khi xử lý
     */
    default OrderResponse getOrderByCode(String orderCode) {
        return getOrderByCode(orderCode, null);
    }
    
    /**
     * Get all orders for a customer
     *
     * @param customerId the ID of the customer
     * @param pageable pagination information
     * @return page of orders
     */
    Page<OrderResponse> getCustomerOrders(String customerId, Pageable pageable);

    /**
     * Lấy khách hàng đơn hàng Summaries.
     *
     * @param customerId định danh khách hàng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu đơn hàng cùng thông tin phân trang
     */
    Page<OrderListItemResponse> getCustomerOrderSummaries(String customerId, Pageable pageable);
    
    /**
     * Get all orders for a branch
     *
     * @param branchId the ID of the branch
     * @param status filter by status (optional)
     * @param pageable pagination information
     * @return page of orders
     */
    Page<OrderResponse> getBranchOrders(String branchId, String status, Pageable pageable);

    /**
     * Lấy chi nhánh đơn hàng Summaries.
     *
     * @param branchId định danh chi nhánh
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu đơn hàng cùng thông tin phân trang
     */
    Page<OrderListItemResponse> getBranchOrderSummaries(String branchId, String status, Pageable pageable);

    /**
     * Get all orders for admin dashboards.
     *
     * @param status filter by status (optional)
     * @param pageable pagination information
     * @return page of orders
     */
    Page<OrderResponse> getAllOrders(String status, Pageable pageable);

    /**
     * Lấy All đơn hàng Summaries.
     *
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu đơn hàng cùng thông tin phân trang
     */
    Page<OrderListItemResponse> getAllOrderSummaries(String status, String keyword, LocalDate orderDate, Pageable pageable);

    /**
     * Đếm đơn theo trạng thái trong phạm vi của tài khoản hiện tại.
     *
     * @param keyword mã đơn, khách hàng, số điện thoại hoặc chi nhánh, có thể rỗng
     * @param orderDate ngày đặt, có thể rỗng
     * @return số đơn theo mã trạng thái
     */
    Map<String, Long> countOrdersByStatus(String keyword, LocalDate orderDate);
    
    /**
     * Update order status
     *
     * @param orderId the ID of the order
     * @param request the status update request
     * @return the updated order response
     */
    OrderResponse updateOrderStatus(String orderId, UpdateOrderStatusRequest request);
    
    /**
     * Cancel an order
     *
     * @param orderId the ID of the order
     * @param customerId the ID of the customer (for verification)
     * @param request the cancellation request
     * @return the cancelled order response
     */
    OrderResponse cancelOrder(String orderId, String customerId, CancelOrderRequest request);
}
