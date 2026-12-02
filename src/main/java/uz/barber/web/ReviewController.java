package uz.barber.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.User;
import uz.barber.security.CurrentUser;
import uz.barber.service.ReviewService;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.dto.ReplyRequest;
import uz.barber.service.dto.ReviewDto;
import uz.barber.service.dto.ReviewSaveDto;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/barbers/{barberId}/reviews")
    public ResponseEntity<List<ReviewDto>> getBarberReviews(@PathVariable Long barberId,
                                                            @Valid GenericCriteria criteria) {
        return ResponseEntity.ok(reviewService.getBarberReviews(barberId, criteria));
    }

    @GetMapping("/reviews/{id}/replies")
    public ResponseEntity<List<ReviewDto>> getReplies(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReplies(id));
    }

    @PostMapping("/reviews")
    public ResponseEntity<ReviewDto> create(@CurrentUser User user, @Valid @RequestBody ReviewSaveDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(user, dto));
    }

    @PatchMapping("/reviews/{id}")
    public ResponseEntity<ReviewDto> update(@CurrentUser User user, @PathVariable Long id,
                                            @Valid @RequestBody ReviewSaveDto dto) {
        return ResponseEntity.ok(reviewService.update(user, id, dto));
    }

    @PostMapping("/reviews/{id}/photo")
    public ResponseEntity<ReviewDto> uploadPhoto(@CurrentUser User user, @PathVariable Long id,
                                                 @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(reviewService.uploadPhoto(user, id, file));
    }

    @PostMapping("/reviews/{id}/replies")
    public ResponseEntity<ReviewDto> reply(@CurrentUser User user, @PathVariable Long id,
                                           @Valid @RequestBody ReplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.reply(user, id, request.text()));
    }

    @GetMapping("/reviews/pending")
    public ResponseEntity<List<BookingDto>> getPending(@CurrentUser User user) {
        return ResponseEntity.ok(reviewService.getPending(user));
    }

    @PostMapping("/reviews/pending/{bookingId}/snooze")
    public ResponseEntity<Void> snooze(@CurrentUser User user, @PathVariable Long bookingId) {
        reviewService.snooze(user, bookingId);
        return ResponseEntity.noContent().build();
    }
}
