package uz.barber.service.payment;

import uz.barber.domain.Booking;
import uz.barber.domain.Payment;
import uz.barber.domain.enumeration.PaymentProvider;

/**
 * One implementation per payment system. Only {@link DemoPaymentGateway} exists for now;
 * Click and Payme gateways will replace it without touching the booking code.
 */
public interface PaymentGateway {

    /**
     * A new, not yet saved payment for the booking deposit.
     */
    Payment createPayment(Booking booking, PaymentProvider provider);

    void confirmPayment(Payment payment);

    void refund(Payment payment);
}
