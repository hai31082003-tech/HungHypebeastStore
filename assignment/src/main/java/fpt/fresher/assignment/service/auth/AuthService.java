package fpt.fresher.assignment.service.auth;

import fpt.fresher.assignment.dto.auth.AccountRequestDTO;

public interface AuthService {
    String register(AccountRequestDTO dto);
    String login(AccountRequestDTO dto);
}
