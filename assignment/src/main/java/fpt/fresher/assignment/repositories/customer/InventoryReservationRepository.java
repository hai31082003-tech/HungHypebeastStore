package fpt.fresher.assignment.repositories.customer;

import fpt.fresher.assignment.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    // Tìm theo sessionId (Cũ)
    List<InventoryReservation> findAllBySessionIdAndStatus(
            String sessionId,
            InventoryReservation.ReservationStatus status
    );

    // ⭐ FIX LỖI: Thêm phương thức tìm theo orderCode
    List<InventoryReservation> findAllByOrderCodeAndStatus(
            String orderCode,
            InventoryReservation.ReservationStatus status
    );

    // Dùng cho Robot quét nhả kho tự động
    List<InventoryReservation> findAllByStatusAndExpiryTimeBefore(
            InventoryReservation.ReservationStatus status,
            LocalDateTime now
    );
}