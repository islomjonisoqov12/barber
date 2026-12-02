package uz.barber.service.impl;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.domain.WorkingHours;
import uz.barber.repository.WorkingHoursRepository;
import uz.barber.service.BarberProfileService;
import uz.barber.service.WorkingHoursService;
import uz.barber.service.dto.WorkingHoursDto;
import uz.barber.service.mapper.WorkingHoursMapper;
import uz.barber.web.error.BadRequestException;

@Service
@Transactional
@RequiredArgsConstructor
public class WorkingHoursServiceImpl implements WorkingHoursService {

    private static final int DAYS_IN_WEEK = 7;
    // Same defaults as get_barber_slots() in functions.sql
    private static final LocalTime DEFAULT_OPEN = LocalTime.of(9, 0);
    private static final LocalTime DEFAULT_CLOSE = LocalTime.of(20, 0);

    private final WorkingHoursRepository workingHoursRepository;
    private final BarberProfileService barberProfileService;
    private final WorkingHoursMapper workingHoursMapper;

    @Override
    @Transactional(readOnly = true)
    public List<WorkingHoursDto> getMine(User user) {
        return toWeek(savedDays(barberProfileService.requireOwnProfile(user)));
    }

    @Override
    public List<WorkingHoursDto> saveMine(User user, List<WorkingHoursDto> week) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        requireFullWeek(week);
        week.forEach(WorkingHoursServiceImpl::requireValidDay);
        Map<Short, WorkingHours> saved = savedDays(barber);
        for (WorkingHoursDto day : week) {
            WorkingHours hours = saved.computeIfAbsent(day.getDayOfWeek(),
                    dayOfWeek -> WorkingHours.builder().barber(barber).build());
            workingHoursMapper.overwrite(hours, day);
        }
        workingHoursRepository.saveAll(saved.values());
        return toWeek(saved);
    }

    private Map<Short, WorkingHours> savedDays(BarberProfile barber) {
        return workingHoursRepository.findAllByBarberId(barber.getId()).stream()
                .collect(Collectors.toMap(WorkingHours::getDayOfWeek, Function.identity()));
    }

    private List<WorkingHoursDto> toWeek(Map<Short, WorkingHours> saved) {
        return IntStream.rangeClosed(1, DAYS_IN_WEEK)
                .mapToObj(day -> saved.containsKey((short) day)
                        ? workingHoursMapper.toDto(saved.get((short) day))
                        : defaultDay((short) day))
                .toList();
    }

    private static WorkingHoursDto defaultDay(short dayOfWeek) {
        return WorkingHoursDto.builder()
                .dayOfWeek(dayOfWeek)
                .open(true)
                .openTime(DEFAULT_OPEN)
                .closeTime(DEFAULT_CLOSE)
                .build();
    }

    private static void requireFullWeek(List<WorkingHoursDto> week) {
        long distinctDays = week.stream().map(WorkingHoursDto::getDayOfWeek).distinct().count();
        if (week.size() != DAYS_IN_WEEK || distinctDays != DAYS_IN_WEEK) {
            throw new BadRequestException("Haftaning har bir kuni uchun bitta qator yuboring");
        }
    }

    private static void requireValidDay(WorkingHoursDto day) {
        if (!day.getOpen()) {
            return;
        }
        if (day.getOpenTime() == null || day.getCloseTime() == null || !day.getOpenTime().isBefore(day.getCloseTime())) {
            throw new BadRequestException("Ish boshlanishi tugashidan oldin bo'lsin");
        }
        boolean hasBreak = day.getBreakFrom() != null || day.getBreakTo() != null;
        if (hasBreak && !isBreakInsideDay(day)) {
            throw new BadRequestException("Tanaffus ish vaqti ichida bo'lsin");
        }
    }

    private static boolean isBreakInsideDay(WorkingHoursDto day) {
        return day.getBreakFrom() != null && day.getBreakTo() != null
                && day.getBreakFrom().isBefore(day.getBreakTo())
                && !day.getBreakFrom().isBefore(day.getOpenTime())
                && !day.getBreakTo().isAfter(day.getCloseTime());
    }
}
