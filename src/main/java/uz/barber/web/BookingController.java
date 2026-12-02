package uz.barber.web;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.criteria.BookingCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.BookingService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.BookingSaveDto;
import uz.barber.service.dto.CheckinRequest;
import uz.barber.service.dto.RescheduleRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/bookings")
    public ResponseEntity<BookingDto> create(@CurrentUser User user, @Valid @RequestBody BookingSaveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(user, dto));
    }

    @GetMapping("/bookings/my")
    public ResponseEntity<List<BookingDto>> getMine(@CurrentUser User user, @Valid BookingCriteria criteria) {
        return ResponseEntity.ok(bookingService.getMine(user, criteria));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<BookingDto> get(@CurrentUser User user, @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.get(user, id));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<BookingDto> cancelByClient(@CurrentUser User user, @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelByClient(user, id));
    }

    @PostMapping("/bookings/{id}/reschedule")
    public ResponseEntity<BookingDto> reschedule(@CurrentUser User user, @PathVariable Long id,
                                                 @Valid @RequestBody RescheduleRequest request) {
        return ResponseEntity.ok(bookingService.reschedule(user, id, request.startTime()));
    }

    @GetMapping("/barbers/me/bookings")
    public ResponseEntity<List<BookingDto>> getBarberBookings(
            @CurrentUser User user, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(bookingService.getBarberBookings(user, date));
    }

    @PostMapping("/barbers/me/bookings/{id}/cancel")
    public ResponseEntity<BookingDto> cancelByBarber(@CurrentUser User user, @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelByBarber(user, id));
    }

    @PostMapping("/barbers/me/checkin")
    public ResponseEntity<BookingDto> checkIn(@CurrentUser User user, @Valid @RequestBody CheckinRequest request) {
        return ResponseEntity.ok(bookingService.checkIn(user, request.code()));
    }
}
