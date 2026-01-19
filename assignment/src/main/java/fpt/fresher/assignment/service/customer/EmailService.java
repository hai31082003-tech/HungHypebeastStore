package fpt.fresher.assignment.service.customer;

import fpt.fresher.assignment.entity.Order;

public interface EmailService {
    /**
     * Gửi email xác nhận sau khi khách hàng đặt hàng thành công.
     * Chứa link tra cứu đơn hàng không cần đăng nhập.
     */
    void sendOrderConfirmation(Order order);
}