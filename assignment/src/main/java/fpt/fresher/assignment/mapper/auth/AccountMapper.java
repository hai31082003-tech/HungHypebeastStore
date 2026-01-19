package fpt.fresher.assignment.mapper.auth;
import fpt.fresher.assignment.dto.auth.AccountRequestDTO;
import fpt.fresher.assignment.entity.Account;
import fpt.fresher.assignment.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public Account toEntity(AccountRequestDTO dto) {
        return Account.builder()
                .username(dto.getUsername())
                .password(dto.getPassword()) // Lưu ý: Cần mã hóa ở Service
                .fullName(dto.getFullName())
                .role(Role.valueOf(dto.getRole().toUpperCase()))
                .build();
    }
}
