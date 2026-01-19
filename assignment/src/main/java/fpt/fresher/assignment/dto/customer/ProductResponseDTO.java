package fpt.fresher.assignment.dto.customer;

import lombok.*;
import java.util.List;

@Data
@Builder
public class ProductResponseDTO {
    private Long id;
    private String name;
    private String categoryName;
    private String thumbnail;
    private List<VariantDetailDTO> variants;

    // Viết chung ở đây, ngay bên dưới các field của class chính
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VariantDetailDTO {
        private Long variantId;
        private String skuCode;
        private String size;
        private String color;
        private Double price;
        private Integer stock;
    }
}