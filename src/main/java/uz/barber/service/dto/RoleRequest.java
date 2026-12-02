package uz.barber.service.dto;

import jakarta.validation.constraints.NotNull;
import uz.barber.domain.enumeration.Role;

public record RoleRequest(@NotNull(message = "Rolni tanlang") Role role) {
}
