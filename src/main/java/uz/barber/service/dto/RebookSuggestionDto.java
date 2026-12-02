package uz.barber.service.dto;

import java.time.Instant;

public record RebookSuggestionDto(Long id, String clientName, String barberName, String serviceName, Instant suggestedTime) {
}
