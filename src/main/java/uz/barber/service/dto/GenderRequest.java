package uz.barber.service.dto;

import jakarta.validation.constraints.NotNull;
import uz.barber.domain.enumeration.Gender;

public record GenderRequest(@NotNull(message = "Jinsni tanlang") Gender gender) {
}
