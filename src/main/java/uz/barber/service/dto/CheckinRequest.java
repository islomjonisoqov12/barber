package uz.barber.service.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckinRequest(@NotBlank(message = "QR kod bo'sh") String code) {
}
