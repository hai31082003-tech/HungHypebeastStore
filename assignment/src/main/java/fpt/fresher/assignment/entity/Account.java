package fpt.fresher.assignment.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Lưu password đã mã hóa

    private String fullName;

    @Enumerated(EnumType.STRING)
    private Role role; // ADMIN hoặc STAFF

    private boolean active = true;
}