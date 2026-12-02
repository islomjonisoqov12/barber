package uz.barber.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.bot.BotNotifier;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.Booking;
import uz.barber.domain.QueueEntry;
import uz.barber.domain.User;
import uz.barber.domain.enumeration.BookingStatus;
import uz.barber.domain.enumeration.QueueSource;
import uz.barber.domain.enumeration.QueueStatus;
import uz.barber.repository.QueueEntryRepository;
import uz.barber.security.RoleGuard;
import uz.barber.service.BarberProfileService;
import uz.barber.service.QueueService;
import uz.barber.service.ReviewService;
import uz.barber.service.dto.QueueDto;
import uz.barber.service.mapper.QueueEntryMapper;
import uz.barber.web.error.BadRequestException;
import uz.barber.web.error.ConflictException;

@Service
@Transactional
@RequiredArgsConstructor
public class QueueServiceImpl implements QueueService {

    private static final int GET_READY_AHEAD = 2;
    private static final int MIN_SERVICE_MINUTES = 5;

    private final QueueEntryRepository queueEntryRepository;
    private final BarberProfileService barberProfileService;
    private final ReviewService reviewService;
    private final QueueEntryMapper queueEntryMapper;
    private final BotNotifier botNotifier;

    @Override
    @Transactional(readOnly = true)
    public QueueDto get(User user, Long barberId) {
        return toClientDto(barberProfileService.requireById(barberId), user);
    }

    @Override
    public QueueDto join(User user, Long barberId) {
        RoleGuard.requireClient(user);
        BarberProfile barber = barberProfileService.requireById(barberId);
        Optional<QueueEntry> current =
                queueEntryRepository.findFirstByClientIdAndStatusIn(user.getId(), QueueEntryRepository.ACTIVE);
        if (current.isPresent() && !current.get().getBarber().getId().equals(barberId)) {
            throw new ConflictException("Siz boshqa sartarosh navbatidasiz");
        }
        if (current.isEmpty()) {
            if (!barber.getWorkingNow()) {
                throw new ConflictException("Sartarosh hozir ishlamayapti");
            }
            enqueue(barber, user, null, QueueSource.APP);
        }
        return toClientDto(barber, user);
    }

    @Override
    @Transactional(readOnly = true)
    public QueueDto getMine(User user) {
        return toBarberDto(barberProfileService.requireOwnProfile(user));
    }

    @Override
    public QueueDto addWalkIn(User user) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        enqueue(barber, null, null, QueueSource.WALKIN);
        return toBarberDto(barber);
    }

    @Override
    public QueueDto next(User user) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        List<QueueEntry> active = queueEntryRepository.findActive(barber.getId());
        if (active.isEmpty()) {
            throw new BadRequestException("Navbat bo'sh");
        }
        if (active.get(0).getStatus() == QueueStatus.IN_SERVICE) {
            finish(active.get(0));
            updateAverageMinutes(barber);
            active = active.subList(1, active.size());
        }
        if (!active.isEmpty()) {
            active.get(0).setStatus(QueueStatus.IN_SERVICE);
            active.get(0).setStartedAt(Instant.now());
            notifyWaiting(barber, active);
        }
        return toBarberDto(barber);
    }

    @Override
    public QueueDto setWorking(User user, boolean working) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        barber.setWorkingNow(working);
        return toBarberDto(barber);
    }

    @Override
    public void addCheckedIn(Booking booking) {
        enqueue(booking.getBarber(), booking.getClient(), booking, QueueSource.APP);
    }

    private void enqueue(BarberProfile barber, User client, Booking booking, QueueSource source) {
        QueueEntry entry = QueueEntry.builder()
                .barber(barber)
                .client(client)
                .booking(booking)
                .source(source)
                .position(queueEntryRepository.findMaxPosition(barber.getId()) + 1)
                .build();
        queueEntryRepository.save(entry);
    }

    private void finish(QueueEntry entry) {
        entry.setStatus(QueueStatus.DONE);
        entry.setFinishedAt(Instant.now());
        Booking booking = entry.getBooking();
        if (booking != null) {
            booking.setStatus(BookingStatus.DONE);
            booking.setDoneAt(entry.getFinishedAt());
            reviewService.requestReview(booking);
        }
    }

    private void updateAverageMinutes(BarberProfile barber) {
        Double average = queueEntryRepository.findRecentAverageMinutes(barber.getId());
        if (average != null) {
            barber.setAvgServiceMinutes(Math.max(MIN_SERVICE_MINUTES, (int) Math.round(average)));
        }
    }

    // active[0] is now in service; whoever has exactly GET_READY_AHEAD people before them should set off
    private void notifyWaiting(BarberProfile barber, List<QueueEntry> active) {
        notifyClient(active.get(0), "✂️ Navbatingiz keldi! " + barber.getDisplayName() + " sizni kutmoqda");
        if (active.size() > GET_READY_AHEAD) {
            notifyClient(active.get(GET_READY_AHEAD), "⏳ Navbatingizga 2 kishi qoldi, yo'lga chiqing!");
        }
    }

    private void notifyClient(QueueEntry entry, String text) {
        if (entry.getClient() != null) {
            botNotifier.notify(entry.getClient().getTelegramId(), text);
        }
    }

    private QueueDto toClientDto(BarberProfile barber, User user) {
        List<QueueEntry> active = queueEntryRepository.findActive(barber.getId());
        int mine = indexOfClient(active, user.getId());
        QueueDto dto = toBaseDto(barber, mine < 0 ? active.size() : mine);
        dto.setSize(active.size());
        dto.setMyStatus(mine < 0 ? null : active.get(mine).getStatus());
        return dto;
    }

    private QueueDto toBarberDto(BarberProfile barber) {
        List<QueueEntry> active = queueEntryRepository.findActive(barber.getId());
        QueueDto dto = toBaseDto(barber, active.size());
        dto.setSize(active.size());
        dto.setEntries(queueEntryMapper.toDto(active));
        return dto;
    }

    private QueueDto toBaseDto(BarberProfile barber, int ahead) {
        QueueDto dto = queueEntryMapper.toQueueDto(barber);
        dto.setAhead(ahead);
        dto.setWaitMinutes(ahead * barber.getAvgServiceMinutes());
        return dto;
    }

    private static int indexOfClient(List<QueueEntry> active, Long clientId) {
        for (int i = 0; i < active.size(); i++) {
            User client = active.get(i).getClient();
            if (client != null && client.getId().equals(clientId)) {
                return i;
            }
        }
        return -1;
    }
}
