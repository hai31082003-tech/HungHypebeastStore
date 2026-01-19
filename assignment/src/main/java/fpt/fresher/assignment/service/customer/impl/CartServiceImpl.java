package fpt.fresher.assignment.service.customer.impl;

import fpt.fresher.assignment.dto.customer.AddToCartRequest;
import fpt.fresher.assignment.dto.customer.CartResponseDTO;
import fpt.fresher.assignment.entity.ProductVariant;
import fpt.fresher.assignment.entity.Cart;
import fpt.fresher.assignment.entity.CartItem;
import fpt.fresher.assignment.repositories.customer.CartRepository;
import fpt.fresher.assignment.repositories.customer.ProductVariantRepository;
import fpt.fresher.assignment.service.customer.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductVariantRepository variantRepository;

    @Override
    @Transactional
    public void addToCart(AddToCartRequest request) {
        ProductVariant variant = variantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại!"));

        Cart cart = cartRepository.findBySessionId(request.getSessionId())
                .orElseGet(() -> cartRepository.save(Cart.builder()
                        .sessionId(request.getSessionId())
                        .items(new ArrayList<>()) // Khởi tạo list tránh Null
                        .build()));

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getVariant().getId().equals(request.getVariantId()))
                .findFirst()
                .orElse(null);

        int totalRequestedQuantity = request.getQuantity();
        if (existingItem != null) {
            totalRequestedQuantity += existingItem.getQuantity();
        }

        if (totalRequestedQuantity > variant.getStockQuantity()) {
            throw new RuntimeException("Rất tiếc, kho chỉ còn " + variant.getStockQuantity() + " sản phẩm.");
        }

        if (existingItem != null) {
            existingItem.setQuantity(totalRequestedQuantity);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .build();
            cart.getItems().add(newItem);
        }
        cartRepository.save(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCart(String sessionId) {
        Cart cart = cartRepository.findBySessionId(sessionId).orElse(null);

        if (cart == null || cart.getItems().isEmpty()) {
            return CartResponseDTO.builder()
                    .items(new ArrayList<>())
                    .totalAmount(0.0)
                    .build();
        }

        List<CartResponseDTO.CartItemDTO> itemDTOs = cart.getItems().stream()
                .map(item -> CartResponseDTO.CartItemDTO.builder()
                        .variantId(item.getVariant().getId())
                        .productName(item.getVariant().getProduct().getName())
                        .size(item.getVariant().getSize())
                        .color(item.getVariant().getColor())
                        .thumbnail(item.getVariant().getProduct().getThumbnail())
                        .price(item.getVariant().getPrice())
                        .quantity(item.getQuantity())
                        .subTotal(item.getVariant().getPrice() * item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        double totalAmount = itemDTOs.stream().mapToDouble(CartResponseDTO.CartItemDTO::getSubTotal).sum();

        return CartResponseDTO.builder()
                .items(itemDTOs)
                .totalAmount(totalAmount)
                .build();
    }

    @Override
    @Transactional
    public void removeItem(String sessionId, Long variantId) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng!"));

        cart.getItems().removeIf(item -> item.getVariant().getId().equals(variantId));
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void updateQuantity(String sessionId, Long variantId, Integer quantity) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng!"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ hàng!"));

        if (quantity > item.getVariant().getStockQuantity()) {
            throw new RuntimeException("Kho không đủ hàng! Hiện còn: " + item.getVariant().getStockQuantity());
        }

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }
        cartRepository.save(cart);
    }
}