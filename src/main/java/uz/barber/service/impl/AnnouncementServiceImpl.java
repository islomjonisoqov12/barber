package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.bot.BotNotifier;
import uz.barber.bot.BotText;
import uz.barber.criteria.base.GenericCriteria;
import uz.barber.domain.Announcement;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.AnnouncementType;
import uz.barber.repository.AnnouncementRepository;
import uz.barber.repository.FollowRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.AnnouncementService;
import uz.barber.service.BarberProfileService;
import uz.barber.service.BookingService;
import uz.barber.service.dto.AnnouncementDto;
import uz.barber.service.dto.AnnouncementSaveDto;
import uz.barber.service.mapper.AnnouncementMapper;
import uz.barber.web.error.BadRequestException;

@Service
@Transactional
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private static final Duration SHOWN_FOR = Duration.ofDays(7);

    private final AnnouncementRepository announcementRepository;
    private final FollowRepository followRepository;
    private final BarberProfileService barberProfileService;
    private final BookingService bookingService;
    private final AnnouncementMapper announcementMapper;
    private final BotNotifier botNotifier;

    @Override
    public AnnouncementDto create(User user, AnnouncementSaveDto dto) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        boolean dayOff = dto.getType() == AnnouncementType.DAY_OFF;
        if (dayOff) {
            requireValidPeriod(dto);
        }
        Announcement announcement = Announcement.builder().barber(barber).build();
        announcementMapper.partialUpdate(announcement, dto);
        if (!dayOff) {
            announcement.setOffFrom(null);
            announcement.setOffTo(null);
        }
        announcementRepository.save(announcement);
        if (dayOff) {
            bookingService.cancelForDayOff(barber, dto.getOffFrom(), dto.getOffTo());
        }
        botNotifier.broadcast(followRepository.findNotifiedChatIds(barber.getId()), messageFor(barber, announcement));
        return announcementMapper.toDto(announcement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementDto> getActive(Long barberId) {
        Instant now = Instant.now();
        return announcementMapper.toDto(announcementRepository.findActive(
                barberId, AnnouncementType.DAY_OFF, now, now.minus(SHOWN_FOR)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementDto> getFeed(User user, GenericCriteria criteria) {
        RoleGuard.requireClient(user);
        return announcementMapper.toDto(announcementRepository.findFeed(user.getId(), criteria.getPageable()));
    }

    private static void requireValidPeriod(AnnouncementSaveDto dto) {
        if (dto.getOffFrom() == null || dto.getOffTo() == null || !dto.getOffFrom().isBefore(dto.getOffTo())) {
            throw new BadRequestException("Dam olish vaqtini to'g'ri kiriting");
        }
        if (dto.getOffTo().isBefore(Instant.now())) {
            throw new BadRequestException("Dam olish vaqti o'tib ketgan");
        }
    }

    private static String messageFor(BarberProfile barber, Announcement announcement) {
        String prefix = switch (announcement.getType()) {
            case DAY_OFF -> "🚫 %s ishlamayman. ".formatted(
                    BotText.period(announcement.getOffFrom(), announcement.getOffTo()));
            case DISCOUNT -> "🔥 ";
            case INFO -> "📢 ";
        };
        return "✂️ " + barber.getDisplayName() + ": " + prefix + announcement.getText();
    }
}
