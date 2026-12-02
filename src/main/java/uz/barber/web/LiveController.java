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
import uz.barber.service.LiveService;
import uz.barber.service.dto.CameraLinkDto;
import uz.barber.service.dto.LiveDto;
import uz.barber.service.dto.LiveFrameRequest;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LiveController {

    private final LiveService liveService;

    @PostMapping("/barbers/me/camera-link")
    public ResponseEntity<CameraLinkDto> createCameraLink(@CurrentUser User user) {
        return ResponseEntity.ok(liveService.createCameraLink(user));
    }

    /**
     * Called by the camera page; it is outside Telegram auth and sends the token from its link instead.
     */
    @PostMapping("/camera/live")
    public ResponseEntity<Void> saveFrame(@Valid @RequestBody LiveFrameRequest request) {
        liveService.saveFrame(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/barbers/{id}/live")
    public ResponseEntity<LiveDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(liveService.get(id));
    }
}
