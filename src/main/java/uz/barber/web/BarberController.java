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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.criteria.NearbyBarberCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.BarberProfileService;
import uz.barber.service.BarberSearchService;
import uz.barber.service.SlotService;
import uz.barber.service.dto.BarberProfileDto;
import uz.barber.service.dto.BarberProfileSaveDto;
import uz.barber.service.dto.HolidayModeRequest;
import uz.barber.service.dto.NearbyBarberDto;
import uz.barber.service.dto.SlotDto;

@RestController
@RequestMapping("/api/barbers")
@RequiredArgsConstructor
public class BarberController {

    private final BarberProfileService barberProfileService;
    private final BarberSearchService barberSearchService;
    private final SlotService slotService;

    @PostMapping
    public ResponseEntity<BarberProfileDto> create(@CurrentUser User user,
                                                   @Valid @RequestBody BarberProfileSaveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(barberProfileService.create(user, dto));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyBarberDto>> findNearby(@CurrentUser User user,
                                                            @Valid NearbyBarberCriteria criteria) {
        return ResponseEntity.ok(barberSearchService.findNearby(user, criteria));
    }

    @GetMapping("/me")
    public ResponseEntity<BarberProfileDto> getMine(@CurrentUser User user) {
        return ResponseEntity.ok(barberProfileService.getMine(user));
    }

    @PutMapping("/me")
    public ResponseEntity<BarberProfileDto> updateMine(@CurrentUser User user,
                                                       @Valid @RequestBody BarberProfileSaveDto dto) {
        return ResponseEntity.ok(barberProfileService.updateMine(user, dto));
    }

    @PutMapping("/me/holiday-mode")
    public ResponseEntity<BarberProfileDto> setHolidayMode(@CurrentUser User user,
                                                           @Valid @RequestBody HolidayModeRequest request) {
        return ResponseEntity.ok(barberProfileService.setHolidayMode(user, request.until()));
    }

    @PostMapping("/me/photo")
    public ResponseEntity<BarberProfileDto> updatePhoto(@CurrentUser User user,
                                                        @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(barberProfileService.updatePhoto(user, file));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarberProfileDto> getById(@CurrentUser User user, @PathVariable Long id) {
        return ResponseEntity.ok(barberProfileService.getById(user, id));
    }

    @GetMapping("/{id}/slots")
    public ResponseEntity<List<SlotDto>> getSlots(@PathVariable Long id,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                                  @RequestParam(required = false) Long serviceId) {
        return ResponseEntity.ok(slotService.getSlots(id, date, serviceId));
    }
}
