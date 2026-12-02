package uz.barber.service.payment;

import java.time.Instant;
import org.springframework.stereotype.Component;
import uz.barber.domain.Booking;
import uz.barber.domain.Payment;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.domain.enumeration.PaymentStatus;

/**
 * No real money moves: every payment succeeds immediately and every refund is instant.
 */
@Component
public class DemoPaymentGateway implements PaymentGateway {

    @Override
    public Payment createPayment(Booking booking, PaymentProvider provider) {
        return Payment.builder()
                .booking(booking)
                .provider(provider)
                .amount(booking.getDepositAmount())
                .demo(true)
                .build();
    }

    @Override
    public void confirmPayment(Payment payment) {
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(Instant.now());
    }

    @Override
    public void refund(Payment payment) {
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundedAt(Instant.now());
    }
}
