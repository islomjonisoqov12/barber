package uz.barber.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.PaymentProvider;
import uz.barber.security.CurrentUser;
import uz.barber.service.GroupBookingService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.GroupBookingDto;
import uz.barber.service.dto.GroupBookingSaveDto;

@RestController
@RequestMapping("/api/group-bookings")
@RequiredArgsConstructor
public class GroupBookingController {

    private final GroupBookingService groupBookingService;

    @PostMapping
    public ResponseEntity<GroupBookingDto> create(@CurrentUser User user, @Valid @RequestBody GroupBookingSaveDto dto) {
        return ResponseEntity.ok(groupBookingService.create(user, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupBookingDto> get(@CurrentUser User user, @PathVariable Long id) {
        return ResponseEntity.ok(groupBookingService.get(user, id));
    }

    @PostMapping("/{id}/pay-all")
    public ResponseEntity<GroupBookingDto> payAll(@CurrentUser User user, @PathVariable Long id,
                                                  @RequestParam PaymentProvider provider) {
        return ResponseEntity.ok(groupBookingService.payAll(user, id, provider));
    }

    @GetMapping("/invite/{code}")
    public ResponseEntity<GroupBookingDto> getByInvite(@CurrentUser User user, @PathVariable String code) {
        return ResponseEntity.ok(groupBookingService.getByInvite(user, code));
    }

    @PostMapping("/invite/{code}/seats/{seatId}")
    public ResponseEntity<BookingDto> takeSeat(@CurrentUser User user, @PathVariable String code,
                                               @PathVariable Long seatId) {
        return ResponseEntity.ok(groupBookingService.takeSeat(user, code, seatId));
    }
}
