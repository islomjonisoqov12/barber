package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.FollowService;
import uz.barber.service.dto.FollowDto;
import uz.barber.service.dto.NotifyRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/barbers/{barberId}/follow")
    public ResponseEntity<Void> follow(@CurrentUser User user, @PathVariable Long barberId) {
        followService.follow(user, barberId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/barbers/{barberId}/follow")
    public ResponseEntity<Void> unfollow(@CurrentUser User user, @PathVariable Long barberId) {
        followService.unfollow(user, barberId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/follows")
    public ResponseEntity<List<FollowDto>> getMine(@CurrentUser User user,
                                                   @RequestParam(required = false) Double lat,
                                                   @RequestParam(required = false) Double lng) {
        return ResponseEntity.ok(followService.getMine(user, lat, lng));
    }

    @PatchMapping("/me/follows/{barberId}/notify")
    public ResponseEntity<Void> setNotify(@CurrentUser User user, @PathVariable Long barberId,
                                          @Valid @RequestBody NotifyRequest request) {
        followService.setNotify(user, barberId, request.enabled());
        return ResponseEntity.noContent().build();
    }
}
