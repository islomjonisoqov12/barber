package uz.barber.service;

import java.time.LocalDate;
import org.springframework.web.multipart.MultipartFile;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.service.dto.BarberProfileDto;
import uz.barber.service.dto.BarberProfileSaveDto;

public interface BarberProfileService {

    BarberProfileDto create(User user, BarberProfileSaveDto dto);

    BarberProfileDto getMine(User user);

    BarberProfileDto updateMine(User user, BarberProfileSaveDto dto);

    /**
     * Holiday mode: every day 08:00-23:00 without a break until the given day; null turns it off.
     */
    BarberProfileDto setHolidayMode(User user, LocalDate until);

    BarberProfileDto updatePhoto(User user, MultipartFile file);

    /**
     * Public profile with the live queue and whether the viewer follows the barber.
     */
    BarberProfileDto getById(User user, Long id);

    /**
     * The current barber's own profile; used by the other barber services.
     */
    BarberProfile requireOwnProfile(User user);

    BarberProfile requireById(Long id);
}
