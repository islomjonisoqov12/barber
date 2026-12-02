package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.BarberServiceService;
import uz.barber.service.dto.ActiveRequest;
import uz.barber.service.dto.BarberServiceDto;
import uz.barber.service.dto.BarberServiceSaveDto;

@RestController
@RequestMapping("/api/barbers")
@RequiredArgsConstructor
public class BarberServiceController {

    private final BarberServiceService barberServiceService;

    @GetMapping("/me/services")
    public ResponseEntity<List<BarberServiceDto>> getMine(@CurrentUser User user) {
        return ResponseEntity.ok(barberServiceService.getMine(user));
    }

    @GetMapping("/{barberId}/services")
    public ResponseEntity<List<BarberServiceDto>> getActiveByBarber(@PathVariable Long barberId) {
        return ResponseEntity.ok(barberServiceService.getActiveByBarber(barberId));
    }

    @PostMapping("/me/services")
    public ResponseEntity<BarberServiceDto> create(@CurrentUser User user,
                                                   @Valid @RequestBody BarberServiceSaveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barberServiceService.create(user, dto));
    }

    @PutMapping("/me/services/{id}")
    public ResponseEntity<BarberServiceDto> update(@CurrentUser User user, @PathVariable Long id,
                                                   @Valid @RequestBody BarberServiceSaveDto dto) {
        return ResponseEntity.ok(barberServiceService.update(user, id, dto));
    }

    @PatchMapping("/me/services/{id}/active")
    public ResponseEntity<BarberServiceDto> setActive(@CurrentUser User user, @PathVariable Long id,
                                                      @Valid @RequestBody ActiveRequest request) {
        return ResponseEntity.ok(barberServiceService.setActive(user, id, request.active()));
    }

    @DeleteMapping("/me/services/{id}")
    public ResponseEntity<Void> delete(@CurrentUser User user, @PathVariable Long id) {
        barberServiceService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
