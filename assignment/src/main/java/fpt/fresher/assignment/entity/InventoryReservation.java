package fpt.fresher.assignment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(nullable = false)
    private String sessionId;

    // ⭐ BỔ SUNG: Dùng để liên kết chính xác với đơn hàng khi Robot quét nhả kho
    @Column(nullable = false)
    private String orderCode;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status; // PENDING, COMPLETED, RELEASED

    public enum ReservationStatus {
        PENDING, COMPLETED, RELEASED
    }
}