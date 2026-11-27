
package com.payal.ecom.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        String orderId,
        String username,
        String status,
        LocalDate orderDate,
        BigDecimal totalAmount,
        List<OrderItemResponse> items
) {}
