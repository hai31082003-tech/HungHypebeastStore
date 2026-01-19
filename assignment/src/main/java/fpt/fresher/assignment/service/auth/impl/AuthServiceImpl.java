package fpt.fresher.assignment.service.auth.impl;

import fpt.fresher.assignment.configuration.JwtTokenProvider;
import fpt.fresher.assignment.dto.auth.AccountRequestDTO;
import fpt.fresher.assignment.entity.Account;
import fpt.fresher.assignment.mapper.auth.AccountMapper;
import fpt.fresher.assignment.repositories.auth.AccountRepository;
import fpt.fresher.assignment.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Import này
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private PasswordEncoder passwordEncoder; // Tiêm bộ mã hóa vào đây

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Override
    public String register(AccountRequestDTO dto) {
        // 1. Kiểm tra trùng tên đăng nhập
        if (accountRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }

        // 2. Chuyển DTO sang Entity
        Account account = accountMapper.toEntity(dto);

        // 3. MÃ HÓA MẬT KHẨU trước khi lưu
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        account.setPassword(encodedPassword);

        // 4. Lưu vào Database
        accountRepository.save(account);

        return "Tạo tài khoản thành công! Mật khẩu đã được mã hóa an toàn.";
    }
    @Override
    public String login(AccountRequestDTO dto) {
        Account account = accountRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại!"));

        if (!passwordEncoder.matches(dto.getPassword(), account.getPassword())) {
            throw new RuntimeException("Mật khẩu không chính xác!");
        }

        String userRole = account.getRole().name();

        // Trả về Token thay vì String thông thường
        return tokenProvider.generateToken(account.getUsername(), userRole);
    }
}