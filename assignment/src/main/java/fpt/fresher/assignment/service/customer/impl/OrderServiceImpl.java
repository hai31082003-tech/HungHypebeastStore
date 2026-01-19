package fpt.fresher.assignment.service.customer.impl;

import fpt.fresher.assignment.dto.customer.CheckoutRequestDTO;
import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.entity.*;
import fpt.fresher.assignment.mapper.customer.OrderMapper;
import fpt.fresher.assignment.repositories.customer.*;
import fpt.fresher.assignment.service.customer.EmailService;
import fpt.fresher.assignment.service.customer.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryReservationRepository reservationRepository;
    private final OrderMapper orderMapper;
    private final EmailService emailService;

    /**
     * CHECKOUT
     * - Tạo Order
     * - Trừ kho
     * - Tạo InventoryReservation
     */
    @Override
    @Transactional
    public OrderResponseDTO createOrder(CheckoutRequestDTO dto) {
        // 1. Tìm giỏ hàng
        Cart cart = cartRepository.findBySessionId(dto.getSessionId())
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại hoặc đã bị xóa!"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống, không thể thanh toán.");
        }

        boolean isCod = "COD".equals(dto.getPaymentMethod());
        LocalDateTime expiredAt = LocalDateTime.now().plusMinutes(15);

        // 2. Khởi tạo đối tượng Order
        Order order = Order.builder()
                .orderCode("HYPE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .sessionId(dto.getSessionId())
                .customerName(dto.getCustomerName())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                // Giả sử bạn đã thêm trường email vào DTO để gửi mail chính xác
                .email(dto.getEmail())
                .paymentMethod(Order.PaymentMethod.valueOf(dto.getPaymentMethod()))
                .status(isCod ? Order.OrderStatus.PENDING : Order.OrderStatus.AWAITING_PAYMENT)
                .createdAt(LocalDateTime.now())
                .paymentExpiredAt(expiredAt)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0;

        // 3. Duyệt giỏ hàng: Lock kho -> Trừ kho -> Tạo Reservation
        for (CartItem cartItem : cart.getItems()) {
            // PESSIMISTIC_WRITE Lock: Đảm bảo "Cái cuối cùng" không bị mua trùng
            ProductVariant variant = variantRepository
                    .findByIdWithLock(cartItem.getVariant().getId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không còn tồn tại!"));

            if (variant.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Rất tiếc, sản phẩm " + variant.getProduct().getName() + " - Size " + variant.getSize() + " vừa hết hàng!");
            }

            // A. Trừ kho thực tế
            variant.setStockQuantity(variant.getStockQuantity() - cartItem.getQuantity());
            variantRepository.save(variant);

            // B. Tạo bản ghi giữ kho (Inventory Reservation)
            InventoryReservation reservation = InventoryReservation.builder()
                    .variant(variant)
                    .sessionId(dto.getSessionId())
                    .orderCode(order.getOrderCode()) // Nên lưu thêm orderCode để dễ tra cứu
                    .quantity(cartItem.getQuantity())
                    .expiryTime(expiredAt)
                    .status(InventoryReservation.ReservationStatus.PENDING)
                    .build();
            reservationRepository.save(reservation);

            // C. Tạo OrderItem (Chụp lại giá lúc mua)
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .variant(variant)
                    .quantity(cartItem.getQuantity())
                    .price(variant.getPrice())
                    .build();

            orderItems.add(orderItem);
            totalAmount += variant.getPrice() * cartItem.getQuantity();
        }

        // 4. Lưu đơn hàng và xóa giỏ hàng
        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        cartRepository.delete(cart);

        // 5. GỬI MAIL XÁC NHẬN (Mục 5 yêu cầu)
        // Bao quanh bằng try-catch để lỗi gửi mail không làm Rollback giao dịch đặt hàng
        try {
            emailService.sendOrderConfirmation(savedOrder);
        } catch (Exception e) {
            log.error("Không thể gửi email xác nhận cho đơn {}: {}", savedOrder.getOrderCode(), e.getMessage());
        }

        return orderMapper.toResponseDTO(savedOrder);
    }

    /**
     * THANH TOÁN THÀNH CÔNG
     */
    @Override
    @Transactional
    public void confirmPayment(String orderCode) {

        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn"));

        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("Đơn đã bị huỷ");
        }

        order.setStatus(Order.OrderStatus.PAID);
        orderRepository.save(order);

        // Chốt toàn bộ reservation
        reservationRepository
                .findAllBySessionIdAndStatus(
                        order.getSessionId(),
                        InventoryReservation.ReservationStatus.PENDING
                )
                .forEach(res -> {
                    res.setStatus(InventoryReservation.ReservationStatus.COMPLETED);
                    reservationRepository.save(res);
                });
    }
    @Override
    public OrderResponseDTO getOrderByCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với mã: " + orderCode));

        // Sử dụng Mapstruct mapper để chuyển đổi Entity sang DTO
        return orderMapper.toResponseDTO(order);
    }
}