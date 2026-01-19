package fpt.fresher.assignment.service.admin;

import fpt.fresher.assignment.dto.customer.OrderResponseDTO;
import fpt.fresher.assignment.entity.Order;
import java.util.List;

public interface ManagementOrderService {
    // Xem danh sách tất cả đơn hàng
    List<OrderResponseDTO> getAllOrders();

    // Xem chi tiết một đơn hàng cụ thể
    OrderResponseDTO getOrderDetail(String orderCode);

    // Cập nhật trạng thái (Duyệt đơn, Giao hàng, Hoàn thành)
    void updateOrderStatus(String orderCode, Order.OrderStatus status);

    // Hủy đơn hàng và hoàn kho
    void cancelOrder(String orderCode);
}