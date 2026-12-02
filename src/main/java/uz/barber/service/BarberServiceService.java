package uz.barber.service;

import java.util.List;
import uz.barber.domain.User;
import uz.barber.service.dto.BarberServiceDto;
import uz.barber.service.dto.BarberServiceSaveDto;

public interface BarberServiceService {

    List<BarberServiceDto> getMine(User user);

    List<BarberServiceDto> getActiveByBarber(Long barberId);

    BarberServiceDto create(User user, BarberServiceSaveDto dto);

    BarberServiceDto update(User user, Long id, BarberServiceSaveDto dto);

    /**
     * Hidden services stay linked to old bookings but clients cannot book them.
     */
    BarberServiceDto setActive(User user, Long id, boolean active);

    void delete(User user, Long id);
}
