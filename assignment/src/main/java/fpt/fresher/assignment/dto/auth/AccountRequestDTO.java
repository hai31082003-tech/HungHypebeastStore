package fpt.fresher.assignment.dto.auth;

import lombok.Data;

@Data
public class AccountRequestDTO {
    private String username;
    private String password;
    private String fullName;
    private String role; // "ADMIN" hoặc "STAFF"
}
