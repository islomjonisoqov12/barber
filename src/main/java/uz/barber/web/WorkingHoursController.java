package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.WorkingHoursService;
import uz.barber.service.dto.WorkingHoursDto;

@RestController
@RequestMapping("/api/barbers/me/working-hours")
@RequiredArgsConstructor
public class WorkingHoursController {

    private final WorkingHoursService workingHoursService;

    @GetMapping
    public ResponseEntity<List<WorkingHoursDto>> getMine(@CurrentUser User user) {
        return ResponseEntity.ok(workingHoursService.getMine(user));
    }

    @PutMapping
    public ResponseEntity<List<WorkingHoursDto>> saveMine(@CurrentUser User user,
                                                          @RequestBody List<@Valid WorkingHoursDto> week) {
        return ResponseEntity.ok(workingHoursService.saveMine(user, week));
    }
}
