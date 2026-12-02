package uz.barber.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.PortfolioPhotoService;
import uz.barber.service.dto.PortfolioPhotoDto;

@RestController
@RequestMapping("/api/barbers")
@RequiredArgsConstructor
public class PortfolioPhotoController {

    private final PortfolioPhotoService portfolioPhotoService;

    @GetMapping("/me/photos")
    public ResponseEntity<List<PortfolioPhotoDto>> getMine(@CurrentUser User user) {
        return ResponseEntity.ok(portfolioPhotoService.getMine(user));
    }

    @GetMapping("/{barberId}/photos")
    public ResponseEntity<List<PortfolioPhotoDto>> getByBarber(@PathVariable Long barberId) {
        return ResponseEntity.ok(portfolioPhotoService.getByBarber(barberId));
    }

    @PostMapping("/me/photos")
    public ResponseEntity<PortfolioPhotoDto> upload(@CurrentUser User user,
                                                    @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(portfolioPhotoService.upload(user, file));
    }

    @DeleteMapping("/me/photos/{id}")
    public ResponseEntity<Void> delete(@CurrentUser User user, @PathVariable Long id) {
        portfolioPhotoService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
