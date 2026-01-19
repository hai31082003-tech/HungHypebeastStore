package fpt.fresher.assignment.mapper.customer;

import fpt.fresher.assignment.dto.customer.ProductResponseDTO;
import fpt.fresher.assignment.entity.Product;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProductMapper {

    public ProductResponseDTO toResponseDTO(Product product) {
        if (product == null) return null;

        // Map danh sách biến thể
        List<ProductResponseDTO.VariantDetailDTO> variantDetails = product.getVariants() == null
                ? Collections.emptyList()
                : product.getVariants().stream()
                .map(v -> ProductResponseDTO.VariantDetailDTO.builder()
                        .variantId(v.getId())
                        .skuCode(v.getSkuCode())
                        .size(v.getSize())
                        .color(v.getColor())
                        .price(v.getPrice())
                        .stock(v.getStockQuantity())
                        .build())
                .toList();

        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .thumbnail(product.getThumbnail())
                .variants(variantDetails)
                .build();
    }
}