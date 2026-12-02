package uz.barber.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import uz.barber.service.dto.SlotDto;

public interface SlotService {

    /**
     * Start times of the day; with a service the slot must fit its duration.
     */
    List<SlotDto> getSlots(Long barberId, LocalDate date, Long serviceId);

    boolean isFree(Long barberId, LocalDate date, LocalTime time, Long serviceId);
}
