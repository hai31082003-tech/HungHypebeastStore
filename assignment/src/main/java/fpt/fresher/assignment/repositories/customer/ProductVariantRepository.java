package fpt.fresher.assignment.repositories.customer;

import fpt.fresher.assignment.entity.ProductVariant;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    /**
     * PESSIMISTIC_WRITE: Khóa dòng này ở tầng Database (SELECT ... FOR UPDATE).
     * Khi khách hàng A đang kiểm tra kho để giữ chỗ, khách hàng B phải đợi
     * cho đến khi Transaction của A hoàn tất.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM ProductVariant v WHERE v.id = :id")
    Optional<ProductVariant> findByIdWithLock(@Param("id") Long id);
}