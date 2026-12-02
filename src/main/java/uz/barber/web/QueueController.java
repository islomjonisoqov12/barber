package uz.barber.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.QueueService;
import uz.barber.service.dto.QueueDto;
import uz.barber.service.dto.WorkingRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    @GetMapping("/queue/{barberId}")
    public ResponseEntity<QueueDto> get(@CurrentUser User user, @PathVariable Long barberId) {
        return ResponseEntity.ok(queueService.get(user, barberId));
    }

    @PostMapping("/queue/{barberId}/join")
    public ResponseEntity<QueueDto> join(@CurrentUser User user, @PathVariable Long barberId) {
        return ResponseEntity.ok(queueService.join(user, barberId));
    }

    @GetMapping("/barbers/me/queue")
    public ResponseEntity<QueueDto> getMine(@CurrentUser User user) {
        return ResponseEntity.ok(queueService.getMine(user));
    }

    @PostMapping("/barbers/me/queue/walkin")
    public ResponseEntity<QueueDto> addWalkIn(@CurrentUser User user) {
        return ResponseEntity.ok(queueService.addWalkIn(user));
    }

    @PostMapping("/barbers/me/queue/next")
    public ResponseEntity<QueueDto> next(@CurrentUser User user) {
        return ResponseEntity.ok(queueService.next(user));
    }

    @PostMapping("/barbers/me/working")
    public ResponseEntity<QueueDto> setWorking(@CurrentUser User user, @Valid @RequestBody WorkingRequest request) {
        return ResponseEntity.ok(queueService.setWorking(user, request.working()));
    }
}
