package uz.barber.service;

import uz.barber.domain.Booking;
import uz.barber.domain.enumeration.PaymentProvider;

public interface PaymentService {

    /**
     * Takes the booking deposit through the payment gateway.
     */
    void chargeDeposit(Booking booking, PaymentProvider provider);

    /**
     * Returns the deposit if it was paid; does nothing otherwise.
     */
    void refundDeposit(Booking booking);
}
