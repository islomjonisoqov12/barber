package uz.barber.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.UserService;
import uz.barber.service.dto.GenderRequest;
import uz.barber.service.dto.NotifyRequest;
import uz.barber.service.dto.RoleRequest;
import uz.barber.service.dto.UserDto;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserDto> getMe(@CurrentUser User user) {
        return ResponseEntity.ok(userService.getMe(user));
    }

    @PostMapping("/role")
    public ResponseEntity<UserDto> chooseRole(@CurrentUser User user, @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(userService.chooseRole(user, request.role()));
    }

    @PatchMapping("/gender")
    public ResponseEntity<UserDto> updateGender(@CurrentUser User user, @Valid @RequestBody GenderRequest request) {
        return ResponseEntity.ok(userService.updateGender(user, request.gender()));
    }

    @PatchMapping("/smart-reminders")
    public ResponseEntity<UserDto> setSmartReminders(@CurrentUser User user, @Valid @RequestBody NotifyRequest request) {
        return ResponseEntity.ok(userService.setSmartReminders(user, request.enabled()));
    }
}
