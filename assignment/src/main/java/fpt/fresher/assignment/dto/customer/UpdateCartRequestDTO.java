package fpt.fresher.assignment.dto.customer;

import lombok.Data;

@Data
public class UpdateCartRequestDTO {
    private String sessionId;
    private Long variantId;
    private Integer quantity;
}