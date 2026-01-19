package fpt.fresher.assignment.service.customer.impl;

import fpt.fresher.assignment.entity.*;
import fpt.fresher.assignment.repositories.customer.*;
import fpt.fresher.assignment.service.customer.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryReservationRepository reservationRepository;

    /**
     * Scheduler huỷ ORDER quá hạn thanh toán
     * - Quyết định dựa trên Order.paymentExpiredAt
     * - InventoryReservation chỉ được release theo Order
     */
    @Override
    @Scheduled(fixedRate = 60000) // 1 phút để test
    @Transactional
    public void releaseExpiredReservations() {

        // 1. Lấy các Order quá hạn thanh toán
        List<Order> expiredOrders =
                orderRepository.findAllByStatusAndPaymentExpiredAtBefore(
                        Order.OrderStatus.AWAITING_PAYMENT,
                        LocalDateTime.now()
                );

        expiredOrders.addAll(
                orderRepository.findAllByStatusAndPaymentExpiredAtBefore(
                        Order.OrderStatus.PENDING,
                        LocalDateTime.now()
                )
        );

        for (Order order : expiredOrders) {

            // Double-check tránh race condition
            if (order.getStatus() == Order.OrderStatus.CANCELLED ||
                    order.getStatus() == Order.OrderStatus.PAID) {
                continue;
            }

            // 2. Hoàn kho dựa trên OrderItem (NGUỒN SỰ THẬT)
            for (OrderItem item : order.getOrderItems()) {
                ProductVariant variant = item.getVariant();
                variant.setStockQuantity(
                        variant.getStockQuantity() + item.getQuantity()
                );
                variantRepository.save(variant);
            }

            // 3. Huỷ Order
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);

            // 4. Release TOÀN BỘ reservation của Order
            reservationRepository
                    .findAllBySessionIdAndStatus(
                            order.getSessionId(),
                            InventoryReservation.ReservationStatus.PENDING
                    )
                    .forEach(res -> {
                        res.setStatus(InventoryReservation.ReservationStatus.RELEASED);
                        reservationRepository.save(res);
                    });
        }
    }
}
