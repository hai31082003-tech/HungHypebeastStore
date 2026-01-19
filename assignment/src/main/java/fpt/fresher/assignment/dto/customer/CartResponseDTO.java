package fpt.fresher.assignment.dto.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponseDTO {
    private List<CartItemDTO> items;
    private Double totalAmount; // Tổng tiền cả giỏ hàng

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemDTO {
        private Long variantId;
        private String productName;
        private String size;
        private String color;
        private String thumbnail;
        private Double price;
        private Integer quantity;
        private Double subTotal;
    }
}