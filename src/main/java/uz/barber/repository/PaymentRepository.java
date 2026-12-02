package uz.barber.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.barber.domain.Payment;
import uz.barber.domain.enumeration.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findFirstByBookingIdAndStatus(Long bookingId, PaymentStatus status);
}
