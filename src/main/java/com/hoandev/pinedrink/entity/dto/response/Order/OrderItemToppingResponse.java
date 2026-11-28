package com.hoandev.pinedrink.entity.dto.response.Order;

import lombok.*;

import java.math.BigDecimal;

/** Dữ liệu topping của mặt hàng trong đơn được trao đổi qua API. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemToppingResponse {
    private String id;
    
    private String toppingId;
    private String toppingCode;
    private String toppingName;
    
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
}
