package uz.barber.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import uz.barber.criteria.AdminBookingCriteria;
import uz.barber.criteria.StatsCriteria;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.repository.BookingRepository;
import uz.barber.repository.HolidayRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberProfileService;
import uz.barber.service.StatsService;
import uz.barber.service.dto.AdminStatsDto;
import uz.barber.service.dto.BarberStatsDto;
import uz.barber.service.dto.BookingDto;
import uz.barber.service.mapper.BookingMapper;
import uz.barber.web.error.BadRequestException;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private static final int MAX_DAYS = 366;

    private final BookingRepository bookingRepository;
    private final HolidayRepository holidayRepository;
    private final BarberProfileService barberProfileService;
    private final BookingMapper bookingMapper;
    private final ObjectMapper objectMapper;

    @Override
    public BarberStatsDto getBarberStats(User user, StatsCriteria criteria) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        requireValidRange(criteria);
        String json = bookingRepository.findBarberStatsJson(
                barber.getId(), criteria.fromOrDefault(), criteria.toOrDefault());
        BarberStatsDto stats = objectMapper.readValue(json, BarberStatsDto.class);
        String insight = holidayRepository.findInsightJson(barber.getId());
        stats.setHolidayInsight(insight == null ? null : objectMapper.readValue(insight, BarberStatsDto.HolidayInsight.class));
        return stats;
    }

    @Override
    public AdminStatsDto getAdminStats(User user, StatsCriteria criteria) {
        RoleGuard.requireAdmin(user);
        requireValidRange(criteria);
        String json = bookingRepository.findAdminStatsJson(criteria.fromOrDefault(), criteria.toOrDefault());
        return objectMapper.readValue(json, AdminStatsDto.class);
    }

    @Override
    public PagedModel<BookingDto> searchBookings(User user, AdminBookingCriteria criteria) {
        RoleGuard.requireAdmin(user);
        LocalDate dayAfterTo = criteria.getTo() == null ? null : criteria.getTo().plusDays(1);
        return new PagedModel<>(bookingRepository.search(
                        criteria.getBarberId(), criteria.getStatus(),
                        startOf(criteria.getFrom()), startOf(dayAfterTo), criteria.getPageable())
                .map(bookingMapper::toDto));
    }

    private static void requireValidRange(StatsCriteria criteria) {
        LocalDate from = criteria.fromOrDefault();
        LocalDate to = criteria.toOrDefault();
        if (from.isAfter(to) || from.plusDays(MAX_DAYS).isBefore(to)) {
            throw new BadRequestException("Sana oralig'i noto'g'ri (ko'pi bilan 1 yil)");
        }
    }

    private static Instant startOf(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }
}
