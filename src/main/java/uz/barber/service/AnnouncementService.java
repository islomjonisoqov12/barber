package uz.barber.service;

import java.util.List;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.User;
import uz.barber.service.dto.AnnouncementDto;
import uz.barber.service.dto.AnnouncementSaveDto;

public interface AnnouncementService {

    /**
     * Saves the announcement and sends it to the followers; a day-off also cancels the bookings in it.
     */
    AnnouncementDto create(User user, AnnouncementSaveDto dto);

    /**
     * Day-offs that are not over yet and announcements from the last week.
     */
    List<AnnouncementDto> getActive(Long barberId);

    /**
     * Announcements of the barbers the client follows, newest first.
     */
    List<AnnouncementDto> getFeed(User user, GenericCriteria criteria);
}
