package fpt.fresher.assignment.dto.customer;

import lombok.Data;

@Data
public class SePayWebhookDTO {
    private String content;      // Nội dung chuyển khoản (Chứa mã đơn hàng)
    private Double transferAmount; // Số tiền khách chuyển
    private String gateway;      // Ngân hàng
    private String transactionDate;
    private String referenceCode; // Mã giao dịch của ngân hàng
}