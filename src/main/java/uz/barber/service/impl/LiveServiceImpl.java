package uz.barber.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.barber.config.AppProperties;
import uz.barber.domain.BarberProfile;
import uz.barber.domain.User;
import uz.barber.repository.QueueEntryRepository;
import uz.barber.security.CameraTokenSigner;
import uz.barber.service.BarberProfileService;
import uz.barber.service.LiveService;
import uz.barber.service.dto.CameraLinkDto;
import uz.barber.service.dto.LiveDto;
import uz.barber.service.dto.LiveFrameRequest;
import uz.barber.web.error.BadRequestException;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LiveServiceImpl implements LiveService {

    private static final Duration LIVE_FOR = Duration.ofSeconds(60);
    private static final String JPEG_DATA_URL = "data:image/jpeg;base64,";

    private final Map<Long, Frame> frames = new ConcurrentHashMap<>();
    private final BarberProfileService barberProfileService;
    private final QueueEntryRepository queueEntryRepository;
    private final CameraTokenSigner cameraTokenSigner;
    private final AppProperties properties;

    @Override
    public CameraLinkDto createCameraLink(User user) {
        BarberProfile barber = barberProfileService.requireOwnProfile(user);
        return new CameraLinkDto(properties.webappLink("/camera?token=" + cameraTokenSigner.issue(barber.getId())));
    }

    @Override
    public void saveFrame(LiveFrameRequest request) {
        Long barberId = cameraTokenSigner.verify(request.token());
        requireJpeg(request.imageBase64());
        frames.put(barberId, new Frame(request.imageBase64(), request.peopleCount(), Instant.now()));
    }

    @Override
    public LiveDto get(Long barberId) {
        BarberProfile barber = barberProfileService.requireById(barberId);
        int appQueue = queueEntryRepository.countActive(barberId);
        Frame frame = frames.get(barberId);
        if (frame == null) {
            return LiveDto.builder().queueCount(appQueue).aiCounted(false).live(false).build();
        }
        int cameraQueue = waitingOnCamera(frame, barber);
        return LiveDto.builder()
                .imageUrl(JPEG_DATA_URL + frame.imageBase64())
                .peopleCount(frame.peopleCount())
                .queueCount(Math.max(appQueue, cameraQueue))
                .aiCounted(cameraQueue > appQueue)
                .updatedAt(frame.receivedAt())
                .live(isFresh(frame))
                .build();
    }

    @Override
    public boolean isLive(Long barberId) {
        Frame frame = frames.get(barberId);
        return frame != null && isFresh(frame);
    }

    // Everyone on camera except the barber at work is waiting
    private static int waitingOnCamera(Frame frame, BarberProfile barber) {
        if (frame.peopleCount() == null) {
            return 0;
        }
        return Math.max(0, frame.peopleCount() - (barber.getWorkingNow() ? 1 : 0));
    }

    private static boolean isFresh(Frame frame) {
        return frame.receivedAt().plus(LIVE_FOR).isAfter(Instant.now());
    }

    private static void requireJpeg(String imageBase64) {
        byte[] image;
        try {
            image = Base64.getDecoder().decode(imageBase64);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Kadr noto'g'ri");
        }
        if (image.length < 2 || image[0] != (byte) 0xFF || image[1] != (byte) 0xD8) {
            throw new BadRequestException("Kadr JPEG formatida bo'lishi kerak");
        }
    }

    private record Frame(String imageBase64, Integer peopleCount, Instant receivedAt) {
    }
}
