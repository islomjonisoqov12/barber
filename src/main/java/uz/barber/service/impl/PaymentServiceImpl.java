package uz.barber.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.domain.Booking;
import uz.barber.domain.Payment;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.domain.enumeration.PaymentStatus;
import uz.barber.repository.PaymentRepository;
import uz.barber.service.PaymentService;
import uz.barber.service.payment.PaymentGateway;

@Service
@Transactional
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    @Override
    public void chargeDeposit(Booking booking, PaymentProvider provider) {
        Payment payment = paymentGateway.createPayment(booking, provider);
        paymentGateway.confirmPayment(payment);
        paymentRepository.save(payment);
    }

    @Override
    public void refundDeposit(Booking booking) {
        paymentRepository.findFirstByBookingIdAndStatus(booking.getId(), PaymentStatus.PAID)
                .ifPresent(paymentGateway::refund);
    }
}
