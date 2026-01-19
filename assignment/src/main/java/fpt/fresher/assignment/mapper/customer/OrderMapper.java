package fpt.fresher.assignment.mapper.customer;

import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.entity.Order;
import fpt.fresher.assignment.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponseDTO toResponseDTO(Order order) {
        if (order == null) return null;

        // 1. Map danh sách OrderItems và làm phẳng thông tin
        List<OrderResponseDTO.OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(item -> OrderResponseDTO.OrderItemDTO.builder()
                        .productName(item.getVariant().getProduct().getName()) // Lấy từ Product
                        .size(item.getVariant().getSize())
                        .color(item.getVariant().getColor())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        // 2. Build Response chính
        OrderResponseDTO response = OrderResponseDTO.builder()
                .orderCode(order.getOrderCode())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .paymentMethod(order.getPaymentMethod().name())
                .items(itemDTOs)
                .createdAt(order.getCreatedAt())
                .build();

        // 3. Logic sinh link QR nếu là thanh toán SePay (Mục 4 yêu cầu)
        if (order.getPaymentMethod() == Order.PaymentMethod.BANK_TRANSFER) {
            String qrUrl = String.format(
                    "https://img.vietqr.io/image/%s-%s-compact.png?amount=%s&addInfo=%s",
                    "mbbank", "123456789", // Thông tin bank anh Hùng
                    order.getTotalAmount().longValue(),
                    order.getOrderCode()
            );
            response.setPaymentQrUrl(qrUrl);
        }

        return response;
    }
}
