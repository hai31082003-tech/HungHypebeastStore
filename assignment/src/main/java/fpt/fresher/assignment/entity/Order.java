package fpt.fresher.assignment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderCode;

    private String sessionId;
    private String customerName;
    private String email; // ⭐ Bổ sung trường này để nhận diện trong Builder
    private String phone;
    private String address;
    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;

    private LocalDateTime createdAt;

    // ⭐ QUAN TRỌNG: Dùng cho Robot quét nhả kho
    private LocalDateTime paymentExpiredAt;

    public enum PaymentMethod {
        COD, BANK_TRANSFER
    }

    public enum OrderStatus {
        AWAITING_PAYMENT,
        PENDING,
        PAID,
        SHIPPING,
        CANCELLED,
        COMPLETED
    }
}
