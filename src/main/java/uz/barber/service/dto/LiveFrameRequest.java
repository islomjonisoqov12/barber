package uz.barber.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One frame from the camera page; the token from the camera link replaces Telegram initData.
 */
public record LiveFrameRequest(
        @NotBlank String token,
        @NotBlank @Size(max = 40_000, message = "Kadr juda katta") String imageBase64,
        @Min(0) @Max(50) Integer peopleCount) {
}
