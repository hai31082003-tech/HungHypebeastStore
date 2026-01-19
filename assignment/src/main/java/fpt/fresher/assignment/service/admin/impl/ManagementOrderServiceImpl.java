package fpt.fresher.assignment.service.admin.impl;

import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.entity.*;
import fpt.fresher.assignment.mapper.customer.OrderMapper;
import fpt.fresher.assignment.repositories.customer.*;
import fpt.fresher.assignment.service.admin.ManagementOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManagementOrderServiceImpl implements ManagementOrderService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryReservationRepository reservationRepository;
    private final OrderMapper orderMapper;

    @Override
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO getOrderDetail(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng: " + orderCode));
        return orderMapper.toResponseDTO(order);
    }

    @Override
    @Transactional
    public void updateOrderStatus(String orderCode, Order.OrderStatus status) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        // Nếu chuyển sang SHIPPING hoặc COMPLETED -> Chốt kho vĩnh viễn
        if (status == Order.OrderStatus.SHIPPING || status == Order.OrderStatus.COMPLETED) {
            reservationRepository.findAllByOrderCodeAndStatus(orderCode, InventoryReservation.ReservationStatus.PENDING)
                    .forEach(res -> {
                        res.setStatus(InventoryReservation.ReservationStatus.COMPLETED);
                        reservationRepository.save(res);
                    });
        }

        order.setStatus(status);
        orderRepository.save(order);
        log.info("Admin cập nhật trạng thái đơn {} sang {}", orderCode, status);
    }

    @Override
    @Transactional
    public void cancelOrder(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        if (order.getStatus() == Order.OrderStatus.CANCELLED) return;

        // 1. Hoàn lại số lượng tồn kho thực tế
        for (OrderItem item : order.getOrderItems()) {
            ProductVariant variant = item.getVariant();
            variant.setStockQuantity(variant.getStockQuantity() + item.getQuantity());
            variantRepository.save(variant);
        }

        // 2. Cập nhật trạng thái đơn
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        // 3. Giải phóng bản ghi giữ kho (nếu có)
        reservationRepository.findAllByOrderCodeAndStatus(orderCode, InventoryReservation.ReservationStatus.PENDING)
                .forEach(res -> {
                    res.setStatus(InventoryReservation.ReservationStatus.RELEASED);
                    reservationRepository.save(res);
                });

        log.info("Admin đã hủy đơn hàng và hoàn kho: {}", orderCode);
    }
}