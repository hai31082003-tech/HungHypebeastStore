package fpt.fresher.assignment.service.customer;

import fpt.fresher.assignment.dto.customer.AddToCartRequest;
import fpt.fresher.assignment.dto.customer.CartResponseDTO;

public interface CartService {

    /**
     * Thêm sản phẩm vào giỏ hoặc tăng số lượng nếu đã tồn tại
     * Có kiểm tra tồn kho (Stock)
     */
    void addToCart(AddToCartRequest request);

    /**
     * Lấy toàn bộ thông tin giỏ hàng dựa trên sessionId (Khách vãng lai)
     * Trả về danh sách món hàng và Tổng tiền
     */
    CartResponseDTO getCart(String sessionId);

    /**
     * Xóa hoàn toàn một món hàng (Size/Màu cụ thể) khỏi giỏ
     */
    void removeItem(String sessionId, Long variantId);

    /**
     * Cập nhật số lượng trực tiếp (Ví dụ khách gõ số hoặc bấm +/-)
     */
    void updateQuantity(String sessionId, Long variantId, Integer quantity);
}