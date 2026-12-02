package uz.barber.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.criteria.AdminBookingCriteria;
import uz.barber.criteria.StatsCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.StatsService;
import uz.barber.service.dto.AdminStatsDto;
import uz.barber.service.dto.BarberStatsDto;
import uz.barber.service.dto.BookingDto;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/barbers/me/stats")
    public ResponseEntity<BarberStatsDto> getBarberStats(@CurrentUser User user, StatsCriteria criteria) {
        return ResponseEntity.ok(statsService.getBarberStats(user, criteria));
    }

    @GetMapping("/admin/stats")
    public ResponseEntity<AdminStatsDto> getAdminStats(@CurrentUser User user, StatsCriteria criteria) {
        return ResponseEntity.ok(statsService.getAdminStats(user, criteria));
    }

    @GetMapping("/admin/bookings")
    public ResponseEntity<PagedModel<BookingDto>> searchBookings(@CurrentUser User user,
                                                                @Valid AdminBookingCriteria criteria) {
        return ResponseEntity.ok(statsService.searchBookings(user, criteria));
    }
}
