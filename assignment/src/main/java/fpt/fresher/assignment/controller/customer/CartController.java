package fpt.fresher.assignment.controller.customer;

import fpt.fresher.assignment.dto.customer.AddToCartRequest;
import fpt.fresher.assignment.dto.customer.CartResponseDTO;
import fpt.fresher.assignment.dto.customer.RemoveItemRequestDTO;
import fpt.fresher.assignment.dto.customer.UpdateCartRequestDTO;
import fpt.fresher.assignment.service.customer.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 1. Thêm sản phẩm vào giỏ hàng
     * Dùng khi khách nhấn nút "Thêm vào giỏ" ở trang danh sách hoặc chi tiết
     */
    @PostMapping("/add")
    public ResponseEntity<String> addToCart(@RequestBody AddToCartRequest request) {
        try {
            cartService.addToCart(request);
            return ResponseEntity.ok("Đã thêm vào giỏ hàng thành công!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 2. Lấy thông tin chi tiết giỏ hàng
     * Hiển thị danh sách món hàng, ảnh, size, màu và TỔNG TIỀN
     */
    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(@RequestParam String sessionId) {
        try {
            return ResponseEntity.ok(cartService.getCart(sessionId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 3. Cập nhật số lượng sản phẩm
     * Dùng khi khách gõ số lượng mới hoặc nhấn +/- trong trang giỏ hàng
     */
    @PutMapping("/update")
    public ResponseEntity<String> updateQuantity(@RequestBody UpdateCartRequestDTO request) {
        try {
            // Lấy dữ liệu từ DTO để truyền vào Service
            cartService.updateQuantity(
                    request.getSessionId(),
                    request.getVariantId(),
                    request.getQuantity()
            );
            return ResponseEntity.ok("Cập nhật số lượng thành công!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 4. Xóa một món hàng khỏi giỏ
     * Dùng khi khách nhấn nút "Xóa" (biểu tượng thùng rác)
     */
    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFromCart(@RequestBody RemoveItemRequestDTO request) {
        cartService.removeItem(request.getSessionId(), request.getVariantId());
        return ResponseEntity.ok("Đã xóa");
    }
}