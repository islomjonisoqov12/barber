package uz.barber.service;

import java.time.LocalDate;
import java.util.List;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.User;
import uz.barber.service.dto.HolidayDto;

public interface HolidayService {

    /** Callback data of the barber button: "holiday:on:{holidayId}". */
    String HOLIDAY_MODE_CALLBACK_PREFIX = "holiday:on:";

    /**
     * Holidays in the next 3 days (map banner): usually none or one.
     */
    List<HolidayDto> getSoon();

    List<HolidayDto> getAll(User admin, GenericCriteria criteria);

    HolidayDto create(User admin, HolidayDto dto);

    void delete(User admin, Long id);

    /**
     * 7 days before a holiday: clients get the free places left at their barber, barbers an offer of holiday mode
     * (daily job).
     */
    void warnUpcoming();

    /**
     * "Turn on" button of the barber warning: longer hours every day until the eve of the holiday.
     *
     * @return the last day of holiday mode
     */
    LocalDate enableHolidayMode(Long telegramId, Long holidayId);
}
