package uz.barber.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.security.CurrentUser;
import uz.barber.service.BookingService;
import uz.barber.service.dto.BookingDto;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final BookingService bookingService;

    @PostMapping("/{bookingId}/demo-pay")
    public ResponseEntity<BookingDto> demoPay(@CurrentUser User user, @PathVariable Long bookingId,
                                              @RequestParam PaymentProvider provider) {
        return ResponseEntity.ok(bookingService.pay(user, bookingId, provider));
    }
}
