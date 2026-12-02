package uz.barber.service;

import org.springframework.data.web.PagedModel;
import uz.barber.criteria.AdminBookingCriteria;
import uz.barber.criteria.StatsCriteria;
import uz.barber.domain.User;
import uz.barber.service.dto.AdminStatsDto;
import uz.barber.service.dto.BarberStatsDto;
import uz.barber.service.dto.BookingDto;

public interface StatsService {

    BarberStatsDto getBarberStats(User user, StatsCriteria criteria);

    AdminStatsDto getAdminStats(User user, StatsCriteria criteria);

    /**
     * Who booked whom: every booking, newest first, with optional filters.
     */
    PagedModel<BookingDto> searchBookings(User user, AdminBookingCriteria criteria);
}
