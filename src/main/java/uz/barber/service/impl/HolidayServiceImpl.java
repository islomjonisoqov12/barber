package uz.barber.service.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.bot.BotMessage;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.InlineButton;
import uz.barber.config.AppProperties;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.Holiday;
import uz.barber.domain.User;
import uz.barber.repository.BarberProfileRepository;
import uz.barber.repository.HolidayRepository;
import uz.barber.repository.UserRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.HolidayService;
import uz.barber.service.dto.HolidayDto;
import uz.barber.service.mapper.HolidayMapper;
import uz.barber.service.projections.HolidayTarget;
import uz.barber.web.error.ConflictException;
import uz.barber.web.error.NotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class HolidayServiceImpl implements HolidayService {

    private static final int WARN_DAYS_BEFORE = 7;
    private static final int BANNER_DAYS_BEFORE = 3;

    private final HolidayRepository holidayRepository;
    private final BarberProfileRepository barberProfileRepository;
    private final UserRepository userRepository;
    private final HolidayMapper holidayMapper;
    private final BotNotifier botNotifier;
    private final AppProperties properties;

    @Override
    @Transactional(readOnly = true)
    public List<HolidayDto> getSoon() {
        LocalDate today = LocalDate.now();
        return holidayMapper.toDto(holidayRepository.findAllByDateBetweenOrderByDateAsc(today, today.plusDays(BANNER_DAYS_BEFORE)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HolidayDto> getAll(User admin, GenericCriteria criteria) {
        RoleGuard.requireAdmin(admin);
        return holidayMapper.toDto(holidayRepository.findAllByOrderByDateDesc(criteria.getPageable()));
    }

    @Override
    public HolidayDto create(User admin, HolidayDto dto) {
        RoleGuard.requireAdmin(admin);
        dto.setId(null);
        return holidayMapper.toDto(holidayRepository.save(holidayMapper.toEntity(dto)));
    }

    @Override
    public void delete(User admin, Long id) {
        RoleGuard.requireAdmin(admin);
        holidayRepository.delete(requireHoliday(id));
    }

    @Override
    @Transactional(readOnly = true)
    public void warnUpcoming() {
        for (Holiday holiday : holidayRepository.findAllByDate(LocalDate.now().plusDays(WARN_DAYS_BEFORE))) {
            botNotifier.broadcast(clientWarnings(holiday));
            botNotifier.broadcast(barberOffers(holiday));
        }
    }

    @Override
    public LocalDate enableHolidayMode(Long telegramId, Long holidayId) {
        Holiday holiday = requireHoliday(holidayId);
        BarberProfile barber = barberProfileRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new NotFoundException("Sartarosh profili topilmadi"));
        LocalDate eve = holiday.getDate().minusDays(1);
        if (eve.isBefore(LocalDate.now())) {
            throw new ConflictException("Bayram allaqachon boshlangan");
        }
        barber.setHolidayModeUntil(eve);
        return eve;
    }

    // Free places are counted once per barber: many clients share a favorite barber
    private List<BotMessage> clientWarnings(Holiday holiday) {
        LocalDate from = LocalDate.now().plusDays(1);
        LocalDate to = holiday.getDate().minusDays(1);
        Map<Long, Integer> freeByBarber = new HashMap<>();
        return userRepository.findHolidayTargets().stream()
                .map(target -> clientWarning(holiday, target, freeByBarber.computeIfAbsent(target.getBarberId(),
                        id -> barberProfileRepository.countFreeSlots(id, from, to))))
                .toList();
    }

    private BotMessage clientWarning(Holiday holiday, HolidayTarget target, int free) {
        String places = free == 0 ? "bo'sh joy qolmadi" : free + " ta bo'sh joy qoldi";
        String text = """
                %sga %d kun qoldi 🌙 Bayram oldidan navbatlar bir necha barobar ko'payadi.
                %s'da bayramgacha %s.""".formatted(holiday.getName(), WARN_DAYS_BEFORE, target.getBarberName(), places);
        return new BotMessage(target.getTelegramId(), text, List.of(List.of(InlineButton.openApp("📅 Bron qilish",
                properties.webappLink("/barbers/" + target.getBarberId() + "/book")))));
    }

    private List<BotMessage> barberOffers(Holiday holiday) {
        String text = """
                %sga %d kun qoldi 🌙 Bayram oldidan mijozlar ko'payadi.
                Bayram rejimini yoqasizmi? Bayramgacha har kuni 08:00–23:00, tanaffussiz bron qabul qilasiz.\
                """.formatted(holiday.getName(), WARN_DAYS_BEFORE);
        List<List<InlineButton>> keyboard = List.of(List.of(
                InlineButton.callback("🌙 Yoqish", HOLIDAY_MODE_CALLBACK_PREFIX + holiday.getId())));
        return barberProfileRepository.findAllChatIds().stream()
                .map(chatId -> new BotMessage(chatId, text, keyboard))
                .toList();
    }

    private Holiday requireHoliday(Long id) {
        return holidayRepository.findById(id).orElseThrow(() -> new NotFoundException("Bayram topilmadi"));
    }
}
