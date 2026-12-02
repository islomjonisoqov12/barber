package uz.barber.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.dto.VoiceBookingDto;
import uz.barber.voice.VoiceBookingService;

@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceController {

    private final VoiceBookingService voiceBookingService;

    @PostMapping(value = "/booking", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VoiceBookingDto> understand(@CurrentUser User user,
                                                      @RequestPart("audio") MultipartFile audio,
                                                      @RequestParam(required = false) Double lat,
                                                      @RequestParam(required = false) Double lng) {
        return ResponseEntity.ok(voiceBookingService.fromMiniApp(user, audio, lat, lng));
    }
}
