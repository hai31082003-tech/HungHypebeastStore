package fpt.fresher.assignment.controller.admin;

import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.dto.customer.OrderStatusUpdateDTO;
import fpt.fresher.assignment.service.admin.ManagementOrderService;
import fpt.fresher.assignment.service.customer.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final ManagementOrderService managementOrderService;
    private final OrderService orderService;

    /**
     * Lấy danh sách toàn bộ đơn hàng (Để nhân viên kho theo dõi đơn mới về)
     */
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        return ResponseEntity.ok(managementOrderService.getAllOrders());
    }

    /**
     * Xem chi tiết một đơn hàng cụ thể dựa trên mã đơn
     */
    @GetMapping("/{orderCode}")
    public ResponseEntity<OrderResponseDTO> getOrderDetail(@PathVariable String orderCode) {
        return ResponseEntity.ok(managementOrderService.getOrderDetail(orderCode));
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

    /**
     * Cập nhật trạng thái đơn hàng (Ví dụ: Chuyển từ PAID -> SHIPPING)
     * Khi chuyển sang SHIPPING, hệ thống sẽ chốt giữ kho vĩnh viễn
     */
    @PatchMapping("/{orderCode}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable String orderCode,
            @RequestBody OrderStatusUpdateDTO dto) {
        try {
            managementOrderService.updateOrderStatus(orderCode, dto.getStatus());
            return ResponseEntity.ok("Cập nhật trạng thái đơn hàng " + orderCode + " thành công.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Hủy đơn hàng thủ công (Theo yêu cầu khách hàng hoặc lỗi thanh toán)
     * Hệ thống tự động hoàn lại số lượng tồn kho
     */
    @PostMapping("/{orderCode}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable String orderCode) {
        try {
            managementOrderService.cancelOrder(orderCode);
            return ResponseEntity.ok("Đơn hàng " + orderCode + " đã được hủy và hoàn kho thành công.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi khi hủy đơn: " + e.getMessage());
        }
    }
}