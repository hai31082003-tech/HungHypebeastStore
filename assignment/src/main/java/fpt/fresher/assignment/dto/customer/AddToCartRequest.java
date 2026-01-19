package fpt.fresher.assignment.dto.customer;

import lombok.Data;

@Data
public class AddToCartRequest {
    private String sessionId; // Mã định danh khách vãng lai
    private Long variantId;   // ID của Size/Màu cụ thể
    private Integer quantity; // Số lượng muốn thêm
}