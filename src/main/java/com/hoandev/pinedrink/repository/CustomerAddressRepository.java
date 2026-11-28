package com.hoandev.pinedrink.repository;

import com.hoandev.pinedrink.entity.CustomerAddress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Truy vấn và lưu dữ liệu địa chỉ khách hàng. */
@Repository
public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, String> {
    /**
     * Finds all customer addresses by customer ID.
     *
     * @param customerId the ID of the customer
     * @return a list of customer addresses
     */
    List<CustomerAddress> findByCustomerId(String customerId);
    /**
     * Tìm địa chỉ khách hàng theo định danh khách hàng.
     *
     * @param customerId định danh khách hàng
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang dữ liệu địa chỉ khách hàng cùng thông tin phân trang
     */
    Page<CustomerAddress> findByCustomerId(String customerId, Pageable pageable);
    /**
     * Tìm địa chỉ khách hàng theo định danh khách hàng, trạng thái địa chỉ mặc định được bật.
     *
     * @param customerId định danh khách hàng
     * @return địa chỉ khách hàng tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<CustomerAddress> findByCustomerIdAndIsDefaultTrue(String customerId);
    /**
     * Tìm địa chỉ khách hàng theo định danh bản ghi, định danh khách hàng.
     *
     * @param id định danh địa chỉ khách hàng
     * @param customerId định danh khách hàng
     * @return địa chỉ khách hàng tìm được, hoặc rỗng nếu không có bản ghi phù hợp
     */
    Optional<CustomerAddress> findByIdAndCustomerId(String id, String customerId);
}
