package fpt.fresher.assignment.dto.customer;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponseDTO {
    private String orderCode;
    private Double totalAmount;
    private String status;
    private String paymentMethod;
    private List<OrderItemDTO> items;
    private LocalDateTime createdAt;

    // TRƯỜNG QUAN TRỌNG: Link ảnh QR cho SePay
    // Nếu là COD thì để null, nếu là BANK_TRANSFER thì trả về link VietQR
    private String paymentQrUrl;

    @Data
    @Builder
    public static class OrderItemDTO {
        private String productName;
        private String size;
        private String color;
        private Integer quantity;
        private Double price;
    }
}