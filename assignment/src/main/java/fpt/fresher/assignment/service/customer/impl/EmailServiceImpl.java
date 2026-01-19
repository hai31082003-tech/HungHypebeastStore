package fpt.fresher.assignment.service.customer.impl;

import fpt.fresher.assignment.entity.Order;
import fpt.fresher.assignment.service.customer.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    @Async // Thêm Async để khách hàng không phải đợi lâu khi gửi mail
    public void sendOrderConfirmation(Order order) {
        try {
            // Kiểm tra nếu đơn hàng không có email thì không gửi
            if (order.getEmail() == null || order.getEmail().isEmpty()) {
                log.warn("Đơn hàng {} không có email khách hàng, bỏ qua gửi mail.", order.getOrderCode());
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // ✅ CẬP NHẬT: Lấy trực tiếp email từ object Order
            String customerEmail = order.getEmail();

            helper.setTo(customerEmail);
            helper.setSubject("HYPE STORE - Xác nhận đơn hàng " + order.getOrderCode());

            // Link tra cứu đơn hàng (Yêu cầu số 5)
            // Lưu ý: Thay localhost thành domain thật khi triển khai
            String trackingLink = "http://localhost:8080/api/v1/public/orders/tracking/" + order.getOrderCode();

            String htmlContent = String.format(
                    "<h3>Cảm ơn bạn đã mua hàng tại Hype Store!</h3>" +
                            "<p>Chào <b>%s</b>,</p>" +
                            "<p>Đơn hàng <b>%s</b> của bạn đã được tiếp nhận thành công.</p>" +
                            "<p>Tổng thanh toán: <b>%,.0f VNĐ</b></p>" +
                            "<p>Phương thức thanh toán: <b>%s</b></p>" +
                            "<p>Thời gian giữ kho: <b>15 phút</b> (đối với chuyển khoản).</p>" +
                            "<br>" +
                            "<p>Để theo dõi trạng thái đơn hàng (Đã thanh toán, Đang giao...), vui lòng bấm vào link dưới đây:</p>" +
                            "<div style='margin: 20px 0;'>" +
                            "  <a href='%s' style='padding: 12px 25px; background-color: #000; color: #fff; text-decoration: none; border-radius: 5px; font-weight: bold;'>" +
                            "    XEM CHI TIẾT ĐƠN HÀNG" +
                            "  </a>" +
                            "</div>" +
                            "<br>" +
                            "<p>Nếu có bất kỳ thắc mắc nào, vui lòng phản hồi lại email này.</p>" +
                            "<p>Trân trọng,<br>Đội ngũ Hype Store</p>",
                    order.getCustomerName(),
                    order.getOrderCode(),
                    order.getTotalAmount(),
                    order.getPaymentMethod(),
                    trackingLink
            );

            helper.setText(htmlContent, true);
            mailSender.send(message);

            log.info("Email xác nhận đã được gửi thành công tới: {}", customerEmail);

        } catch (MessagingException e) {
            log.error("Lỗi khi gửi mail cho đơn hàng {}: {}", order.getOrderCode(), e.getMessage());
        }
    }
}