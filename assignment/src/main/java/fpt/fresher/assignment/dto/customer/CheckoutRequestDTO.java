package fpt.fresher.assignment.dto.customer;

import lombok.Data;

@Data
public class CheckoutRequestDTO {
    private String sessionId;
    private String customerName;
    private String email;
    private String phone;
    private String address;
    private String paymentMethod; // "COD" hoặc "BANK_TRANSFER"
}
