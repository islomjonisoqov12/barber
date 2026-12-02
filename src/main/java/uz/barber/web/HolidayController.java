package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.HolidayService;
import uz.barber.service.dto.HolidayDto;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HolidayController {

    private final HolidayService holidayService;

    @GetMapping("/holidays/soon")
    public ResponseEntity<List<HolidayDto>> getSoon() {
        return ResponseEntity.ok(holidayService.getSoon());
    }

    @GetMapping("/admin/holidays")
    public ResponseEntity<List<HolidayDto>> getAll(@CurrentUser User user, @Valid GenericCriteria criteria) {
        return ResponseEntity.ok(holidayService.getAll(user, criteria));
    }

    @PostMapping("/admin/holidays")
    public ResponseEntity<HolidayDto> create(@CurrentUser User user, @Valid @RequestBody HolidayDto dto) {
        return ResponseEntity.ok(holidayService.create(user, dto));
    }

    @DeleteMapping("/admin/holidays/{id}")
    public ResponseEntity<Void> delete(@CurrentUser User user, @PathVariable Long id) {
        holidayService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
