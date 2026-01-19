package fpt.fresher.assignment.controller.auth;

import fpt.fresher.assignment.dto.auth.AccountRequestDTO;
import fpt.fresher.assignment.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService; // Inject Interface để xử lý nghiệp vụ

    /**
     * API Tạo tài khoản mới cho Staff/Admin
     * @param dto Thông tin tài khoản từ client gửi lên
     * @return Thông báo kết quả thành công hoặc lỗi
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody AccountRequestDTO dto) {
        try {
            // Gọi service để thực hiện logic đăng ký
            String result = authService.register(dto);
            return new ResponseEntity<>(result, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            // Xử lý các lỗi nghiệp vụ như trùng tên đăng nhập
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            // Xử lý các lỗi hệ thống khác
            return new ResponseEntity<>("Có lỗi xảy ra trong quá trình xử lý.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody AccountRequestDTO dto) {
        try {
            String message = authService.login(dto);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // Đối với ứng dụng dùng Token (Stateless), Logout chủ yếu xử lý ở Front-end
        // bằng cách xóa Token khỏi LocalStorage/Cookie.
        // Backend chỉ cần phản hồi thành công.
        return ResponseEntity.ok("Đăng xuất thành công!");
    }

}