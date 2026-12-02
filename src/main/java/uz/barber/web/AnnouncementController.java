package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.AnnouncementService;
import uz.barber.service.dto.AnnouncementDto;
import uz.barber.service.dto.AnnouncementSaveDto;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @PostMapping("/barbers/me/announcements")
    public ResponseEntity<AnnouncementDto> create(@CurrentUser User user, @Valid @RequestBody AnnouncementSaveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(announcementService.create(user, dto));
    }

    @GetMapping("/barbers/{barberId}/announcements")
    public ResponseEntity<List<AnnouncementDto>> getActive(@PathVariable Long barberId) {
        return ResponseEntity.ok(announcementService.getActive(barberId));
    }

    @GetMapping("/follows/announcements")
    public ResponseEntity<List<AnnouncementDto>> getFeed(@CurrentUser User user, @Valid GenericCriteria criteria) {
        return ResponseEntity.ok(announcementService.getFeed(user, criteria));
    }
}
