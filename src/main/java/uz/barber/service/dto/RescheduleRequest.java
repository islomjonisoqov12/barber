package uz.barber.service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record RescheduleRequest(
        @NotNull(message = "Vaqtni tanlang") @Future(message = "O'tgan vaqtni tanlab bo'lmaydi") Instant startTime) {
}
