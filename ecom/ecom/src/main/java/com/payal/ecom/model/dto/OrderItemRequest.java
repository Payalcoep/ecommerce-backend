
package com.payal.ecom.model.dto;

import jakarta.validation.constraints.Min;

public record OrderItemRequest(

        @Min(value = 1, message = "Product ID must be valid")
        int productId,

        @Min(value = 1, message = "Quantity must be at least 1")
        int quantity

) {}
