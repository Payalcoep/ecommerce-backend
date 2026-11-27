
package com.payal.ecom.Controller;

import com.payal.ecom.model.dto.OrderRequest;
import com.payal.ecom.model.dto.OrderResponse;
import com.payal.ecom.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication
    ) {

        OrderResponse response = orderService.placeOrder(
                request,
                authentication.getName()
        );

        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED
        );
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getMyOrders(authentication.getName())
        );
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable String orderId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                orderService.getOrder(
                        orderId,
                        authentication.getName()
                )
        );
    }
}
