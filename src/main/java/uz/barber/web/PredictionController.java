package uz.barber.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.PredictionService;
import uz.barber.service.dto.RebookSuggestionDto;

@RestController
@RequestMapping("/api/admin/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/run-now")
    public ResponseEntity<RebookSuggestionDto> runNow(@CurrentUser User user, @RequestParam Long clientId) {
        return ResponseEntity.ok(predictionService.runNow(user, clientId));
    }
}
