package uz.barber.service;

import java.util.List;
import uz.barber.domain.User;
import uz.barber.service.dto.WorkingHoursDto;

public interface WorkingHoursService {

    /**
     * All 7 days; a day never saved shows the default 09:00-20:00 that slots use.
     */
    List<WorkingHoursDto> getMine(User user);

    /**
     * Saves the whole week (exactly one entry per day); slots and the map use it at once.
     */
    List<WorkingHoursDto> saveMine(User user, List<WorkingHoursDto> week);
}
