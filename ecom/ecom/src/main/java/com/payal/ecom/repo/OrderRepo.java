
package com.payal.ecom.repo;

import com.payal.ecom.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(String orderId);

    List<Order> findByUser_UsernameOrderByOrderDateDesc(String username);

    Optional<Order> findByOrderIdAndUser_Username(
            String orderId,
            String username
    );
}
