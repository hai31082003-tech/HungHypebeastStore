package fpt.fresher.assignment.repositories.customer;

import fpt.fresher.assignment.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);

    Optional<Order> findFirstBySessionIdOrderByCreatedAtDesc(String sessionId);

    List<Order> findAllByStatusAndPaymentExpiredAtBefore(
            Order.OrderStatus status,
            LocalDateTime time
    );
}
