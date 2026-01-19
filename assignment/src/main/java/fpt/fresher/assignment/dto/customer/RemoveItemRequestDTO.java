package fpt.fresher.assignment.dto.customer;

import lombok.Data;

@Data
public class RemoveItemRequestDTO {
    private String sessionId;
    private Long variantId;
}
