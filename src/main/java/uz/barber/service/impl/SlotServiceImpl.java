package uz.barber.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.BarberServiceRepository;
import uz.barber.service.SlotService;
import uz.barber.service.dto.SlotDto;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SlotServiceImpl implements SlotService {

    private static final TypeReference<List<SlotDto>> SLOT_LIST = new TypeReference<>() {
    };
    private static final DateTimeFormatter SLOT_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final BarberProfileRepository barberProfileRepository;
    private final BarberServiceRepository barberServiceRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<SlotDto> getSlots(Long barberId, LocalDate date, Long serviceId) {
        Integer minutes = serviceId == null ? null : serviceMinutes(barberId, serviceId);
        String json = barberProfileRepository.findSlotsJson(barberId, date, minutes);
        return objectMapper.readValue(json, SLOT_LIST);
    }

    @Override
    public boolean isFree(Long barberId, LocalDate date, LocalTime time, Long serviceId) {
        String slot = time.format(SLOT_TIME);
        return getSlots(barberId, date, serviceId).stream()
                .anyMatch(s -> s.getTime().equals(slot) && SlotDto.FREE.equals(s.getStatus()));
    }

    private Integer serviceMinutes(Long barberId, Long serviceId) {
        return barberServiceRepository.findByIdAndBarberId(serviceId, barberId)
                .orElseThrow(() -> new NotFoundException("Xizmat topilmadi"))
                .getDurationMinutes();
    }
}
