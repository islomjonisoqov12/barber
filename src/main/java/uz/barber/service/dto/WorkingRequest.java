package uz.barber.service.dto;

import jakarta.validation.constraints.NotNull;

public record WorkingRequest(@NotNull Boolean working) {
}
