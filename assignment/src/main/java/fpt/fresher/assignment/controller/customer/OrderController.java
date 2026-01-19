package fpt.fresher.assignment.controller.customer;

import fpt.fresher.assignment.dto.customer.CheckoutRequestDTO;
import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.dto.customer.OrderStatusUpdateDTO;
import fpt.fresher.assignment.dto.customer.SePayWebhookDTO;
import fpt.fresher.assignment.entity.Order;
import fpt.fresher.assignment.service.customer.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestController
@RequestMapping("/api/v1/public/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 1. API Đặt hàng (Checkout)
     * Dùng để test luồng: Trừ kho, tạo Reservation 15p, tạo đơn hàng.
     */
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDTO> checkout(@RequestBody CheckoutRequestDTO dto) {
        return ResponseEntity.ok(orderService.createOrder(dto));
    }

    /**
     * 2. API Xác nhận thanh toán (Dùng cho Admin xác nhận tay)
     */
    @PostMapping("/{orderCode}/confirm-payment")
    public ResponseEntity<String> confirmPayment(@PathVariable String orderCode) {
        try {
            orderService.confirmPayment(orderCode);
            return ResponseEntity.ok("Xác nhận thanh toán thành công cho đơn: " + orderCode);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/tracking/{orderCode}")
    public ResponseEntity<OrderResponseDTO> getOrderByCode(@PathVariable String orderCode) {
        // Phương thức này sẽ gọi vào Service để lấy thông tin đơn hàng
        return ResponseEntity.ok(orderService.getOrderByCode(orderCode));
    }
    @PostMapping("/sepay-webhook")
    public ResponseEntity<String> handleSePayWebhook(@RequestBody SePayWebhookDTO webhookData) {
        log.info("Nhận Webhook từ SePay: {}", webhookData);

        // 1. Tìm mã đơn hàng trong nội dung chuyển khoản
        // Ví dụ: "Thanh toan don HYPE-ABC12345" -> trích xuất "HYPE-ABC12345"
        String orderCode = extractOrderCode(webhookData.getContent());

        if (orderCode != null) {
            try {
                // 2. Gọi hàm confirmPayment đã viết trước đó
                orderService.confirmPayment(orderCode);
                return ResponseEntity.ok("Success");
            } catch (Exception e) {
                log.error("Lỗi xác nhận đơn hàng từ Webhook: {}", e.getMessage());
            }
        }

        return ResponseEntity.badRequest().body("Order not found or Invalid");
    }

    private String extractOrderCode(String content) {
        // Logic dùng Regex để tìm chuỗi "HYPE-XXXXXX" trong nội dung
        Pattern pattern = Pattern.compile("HYPE-[A-Z0-9]+");
        Matcher matcher = pattern.matcher(content.toUpperCase());
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

}