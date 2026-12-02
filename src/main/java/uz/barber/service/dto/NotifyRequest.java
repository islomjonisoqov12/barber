package uz.barber.service.dto;

import jakarta.validation.constraints.NotNull;

public record NotifyRequest(@NotNull Boolean enabled) {
}
